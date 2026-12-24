package io.github.mrjimin.redstone.paper.error

import io.github.mrjimin.redstone.paper.annotation.ExceptionHandler
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.isSubclassOf
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.isAccessible

internal class ErrorHandlers(beans: List<Any>, private val logger: Logger) {
    private class Handler(val bean: Any, val function: KFunction<*>, val type: Class<*>)

    private val handlers = beans.flatMap { bean ->
        bean::class.memberFunctions.filter { it.hasAnnotation<ExceptionHandler>() }.map { handler(bean, it) }
    }

    /** Returns false when no handler accepts the error. */
    fun handle(error: Throwable, context: ErrorContext): Boolean {
        val handler = handlers.filter { it.type.isInstance(error) }
            .minByOrNull { distance(error.javaClass, it.type) } ?: return false
        try {
            if (handler.function.valueParameters.size == 1) handler.function.call(handler.bean, error)
            else handler.function.call(handler.bean, error, context)
        } catch (e: Exception) {
            logger.log(Level.SEVERE, "Exception handler failed for ${context.source}", e)
            return false
        }
        return true
    }

    private fun handler(bean: Any, function: KFunction<*>): Handler {
        val name = "${bean::class.simpleName}.${function.name}"
        val types = function.valueParameters.map { it.type.classifier as? KClass<*> }
        val error = types.firstOrNull()
        require(!function.isSuspend && error != null && error.isSubclassOf(Throwable::class)) {
            "$name: must be a regular function whose first parameter is an exception"
        }
        require(types.size == 1 || types.size == 2 && types[1] == ErrorContext::class) {
            "$name: the second parameter must be an ErrorContext"
        }
        function.isAccessible = true
        return Handler(bean, function, error.java)
    }

    private fun distance(from: Class<*>, to: Class<*>): Int =
        generateSequence<Class<*>>(from) { it.superclass }.indexOf(to)
}
