package io.github.mrjimin.redstone.beans

import io.github.mrjimin.redstone.RedstoneException
import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import java.lang.reflect.InvocationTargetException
import java.util.Collections
import java.util.IdentityHashMap
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.jvm.isAccessible

internal class BeanLifecycle {
    private val known: MutableSet<Any> = Collections.newSetFromMap(IdentityHashMap())
    private val managed = mutableListOf<Any>()

    fun ignore(instance: Any) {
        known += instance
    }

    fun initialize(instance: Any) {
        if (!known.add(instance)) return
        invoke<PostConstruct>(instance)
        managed += instance
    }

    fun destroy(onError: (Any, Throwable) -> Unit) {
        managed.asReversed().forEach { instance ->
            runCatching {
                val destroyed = invoke<PreDestroy>(instance)
                if (instance is AutoCloseable && "close" !in destroyed) instance.close()
            }.onFailure { onError(instance, it) }
        }
        managed.clear()
        known.clear()
    }

    private inline fun <reified A : Annotation> invoke(instance: Any): List<String> {
        val functions = instance::class.memberFunctions
            .filter { function -> function.annotations.any { it is A } }

        functions.forEach { function ->
            if (function.parameters.size != 1 || function.isSuspend) {
                throw RedstoneException("${function.name} must be a non-suspend function without parameters")
            }
            function.isAccessible = true
            try {
                function.call(instance)
            } catch (e: InvocationTargetException) {
                throw RedstoneException("${instance::class.simpleName}.${function.name} failed", e.targetException)
            }
        }
        return functions.map { it.name }
    }
}
