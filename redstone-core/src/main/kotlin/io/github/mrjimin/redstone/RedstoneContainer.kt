package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotations.Bean
import io.github.mrjimin.redstone.annotations.Primary
import io.github.mrjimin.redstone.annotations.Start
import io.github.mrjimin.redstone.annotations.Stop
import java.util.Collections
import java.util.IdentityHashMap
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.isSubclassOf
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.isAccessible

class RedstoneContainer {
    private class Definition(
        val type: KClass<*>,
        val function: KFunction<*>,
        val owner: KClass<*>? = null,
    ) {
        val isPrimary: Boolean
            get() = if (owner == null) type.hasAnnotation<Primary>() else function.hasAnnotation<Primary>()
    }

    private val registered = mutableMapOf<KClass<*>, Any>()
    private val definitions = mutableListOf<Definition>()
    private val instances = mutableMapOf<Definition, Any>()
    private val creating = mutableSetOf<Definition>()
    private val created = mutableListOf<Any>()
    private val started = identitySet()
    private val beans = identitySet()

    fun <T : Any> registerInstance(instance: T, vararg types: KClass<in T>) {
        registered[instance::class] = instance
        types.forEach { registered[it] = instance }
    }

    fun load(types: Collection<KClass<*>>): List<Any> {
        val added = mutableListOf<Definition>()
        types.filterNot { it.isAbstract }
            .filter { type -> definitions.none { it.owner == null && it.type == type } }
            .forEach { type ->
                added += define(type)
                type.memberFunctions
                    .filter { it.hasAnnotation<Bean>() }
                    .forEach { added += Definition(it.returnType.classifier as KClass<*>, it, type) }
            }
        definitions += added
        return added.map { create(it) }
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> get(type: KClass<T>): T = (registered[type] ?: create(find(type))) as T

    fun start() {
        check(started.isEmpty()) { "이미 시작됨" }
        created.forEach {
            invoke<Start>(it)
            started += it
        }
    }

    fun close(onError: (Any, Throwable) -> Unit = { _, error -> throw error }) {
        created.asReversed().forEach { instance ->
            runCatching {
                if (instance in started) invoke<Stop>(instance)
                if (instance in beans && instance is AutoCloseable) instance.close()
            }.onFailure { onError(instance, it) }
        }
        listOf(started, beans, created, definitions).forEach { it.clear() }
        instances.clear()
        registered.clear()
    }

    private fun find(type: KClass<*>): Definition {
        val candidates = definitions.filter { it.type.isSubclassOf(type) }
        if (candidates.isEmpty()) {
            check(!type.isAbstract) { "구현체 없음: ${type.simpleName}" }
            return define(type).also { definitions += it }
        }
        return candidates.singleOrNull()
            ?: candidates.singleOrNull { it.isPrimary }
            ?: error("후보 ${candidates.size}개: ${type.simpleName}")
    }

    private fun define(type: KClass<*>) =
        Definition(type, type.primaryConstructor ?: error("생성자 없음: ${type.simpleName}"))

    private fun create(definition: Definition): Any {
        instances[definition]?.let { return it }
        check(creating.add(definition)) { "순환 참조: ${definition.type.simpleName}" }

        try {
            val function = definition.function.apply { isAccessible = true }
            val args = function.parameters.map {
                if (it.kind == KParameter.Kind.INSTANCE) get(definition.owner!!)
                else get(it.type.classifier as KClass<*>)
            }
            val instance = requireNotNull(function.call(*args.toTypedArray())) { "null 반환: ${function.name}" }

            instances[definition] = instance
            if (definition.owner != null) beans += instance
            if (created.none { it === instance }) created += instance
            return instance
        } finally {
            creating -= definition
        }
    }

    private inline fun <reified A : Annotation> invoke(instance: Any) {
        instance::class.memberFunctions
            .filter { function -> function.annotations.any { it is A } }
            .forEach {
                it.isAccessible = true
                it.call(instance)
            }
    }

    private fun identitySet(): MutableSet<Any> = Collections.newSetFromMap(IdentityHashMap())
}