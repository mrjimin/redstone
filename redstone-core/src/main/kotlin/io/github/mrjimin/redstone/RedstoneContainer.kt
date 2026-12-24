package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotations.PostConstruct
import io.github.mrjimin.redstone.annotations.PreDestroy
import kotlin.reflect.KClass
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.isAccessible

class RedstoneContainer {
    private val instances = mutableMapOf<KClass<*>, Any>()
    private val creating = linkedSetOf<KClass<*>>()
    private val created = mutableListOf<Any>()

    fun registerInstance(instance: Any) {
        instances[instance::class] = instance
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> get(type: KClass<T>): T {
        instances[type]?.let { return it as T }

        check(type !in creating)
        check(!type.isAbstract)

        val constructor = type.primaryConstructor
            ?: error("${type.simpleName}: 주 생성자 누락")

        creating += type
        try {
            val args = constructor.parameters.map { get(it.type.classifier as KClass<*>) }
            val instance = constructor.call(*args.toTypedArray())
            invokeAnnotated<PostConstruct>(instance)
            instances[type] = instance
            created += instance
            return instance
        } finally {
            creating -= type
        }
    }

    fun close(onError: (Any, Throwable) -> Unit) {
        created.asReversed().forEach { instance ->
            runCatching { invokeAnnotated<PreDestroy>(instance) }
                .onFailure { onError(instance, it) }
        }
        created.clear()
        instances.clear()
    }

    private inline fun <reified A : Annotation> invokeAnnotated(instance: Any) {
        instance::class.memberFunctions
            .filter { it.hasAnnotation<A>() }
            .forEach {
                check(it.parameters.size == 1 && !it.isSuspend)
                it.isAccessible = true
                it.call(instance)
            }
    }
}