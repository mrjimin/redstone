package io.github.mrjimin.redstone.paper.scheduler

import io.github.mrjimin.redstone.paper.annotation.Scheduled
import io.github.mrjimin.redstone.paper.error.ErrorContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.reflect.InvocationTargetException
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.reflect.KFunction
import kotlin.reflect.full.callSuspend
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.jvm.isAccessible
import kotlin.time.Duration.Companion.seconds

internal class ScheduledRegistrar(
    private val scope: CoroutineScope,
    private val logger: Logger,
    private val onError: (Throwable, ErrorContext) -> Boolean = { _, _ -> false },
) {
    fun register(beans: List<Any>) {
        beans.forEach { component ->
            component::class.memberFunctions.forEach { function ->
                val info = function.findAnnotation<Scheduled>() ?: return@forEach
                start(component, function, info)
            }
        }
    }

    private fun start(component: Any, function: KFunction<*>, info: Scheduled) {
        val name = "${component::class.simpleName}.${function.name}"
        require(function.isSuspend) { "$name: must be a suspend function" }
        require(function.parameters.size == 1) { "$name: must not have parameters" }
        require(info.fixedDelay > 0) { "$name: fixedDelay must be at least 1" }
        function.isAccessible = true

        scope.launch {
            delay(info.initialDelay.seconds)
            while (true) {
                run(name) { function.callSuspend(component) }
                delay(info.fixedDelay.seconds)
            }
        }
    }

    private suspend fun run(name: String, task: suspend () -> Unit) {
        try {
            task()
        } catch (e: Exception) {
            val cause = (e as? InvocationTargetException)?.targetException ?: e
            if (cause is CancellationException) throw cause
            if (!onError(cause, ErrorContext(name))) logger.log(Level.SEVERE, "Scheduled task failed: $name", cause)
        }
    }
}
