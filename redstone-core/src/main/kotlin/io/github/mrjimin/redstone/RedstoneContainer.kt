package io.github.mrjimin.redstone

import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

class RedstoneContainer {
    private val instances = mutableMapOf<KClass<*>, Any>()
    private val creating = linkedSetOf<KClass<*>>()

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
            instances[type] = instance
            return instance
        } finally {
            creating -= type
        }
    }
}