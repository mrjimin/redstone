package io.github.mrjimin.redstone.context

import io.github.mrjimin.redstone.RedstoneException
import io.github.mrjimin.redstone.annotation.Bean
import io.github.mrjimin.redstone.annotation.Conditional
import io.github.mrjimin.redstone.annotation.ConfigurationProperties
import io.github.mrjimin.redstone.annotation.Import
import io.github.mrjimin.redstone.annotation.Order
import io.github.mrjimin.redstone.annotation.Primary
import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.beans.BeanDefinition
import io.github.mrjimin.redstone.beans.BeanFactory
import io.github.mrjimin.redstone.beans.constructorOf
import io.github.mrjimin.redstone.config.ConfigBinder
import io.github.mrjimin.redstone.config.ConfigSource
import java.lang.reflect.Modifier
import kotlin.reflect.KAnnotatedElement
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.jvm.jvmErasure

internal class BeanDefinitionReader(
    private val factory: BeanFactory,
    private val configSource: ConfigSource,
    private val loader: ClassLoader,
) : ConditionContext {
    private var current: Environment? = null
    override val environment: Environment
        get() = current ?: Environment(configSource).also { current = it }

    private class Bound(val type: KClass<*>, val properties: ConfigurationProperties, val instance: Any)
    private val bound = mutableListOf<Bound>()

    init {
        factory.values = { parameter, expression ->
            val key = expression.substringBefore(':')
            val fallback = if (':' in expression) expression.substringAfter(':') else null
            (environment[key] ?: fallback)?.let { ConfigBinder.value(it, parameter.type, key) }
        }
    }

    override val classLoader: ClassLoader get() = loader

    override fun hasBean(type: Class<*>) = factory.has(type)

    private val files = mutableMapOf<String, Map<String, Any?>>()
    private val registered = mutableSetOf<KClass<*>>()

    fun read(type: KClass<*>) {
        if (type.java.isInterface || type.isAbstract || !registered.add(type) || !matches(type)) return

        val properties = type.findAnnotation<ConfigurationProperties>()
        val name = nameOf(type, type.simpleName!!)

        factory.add(definition(name, type, type) { create(type, properties) })

        readImports(type)

        type.memberFunctions
            .filter { it.hasAnnotation<Bean>() && matches(it) }
            .forEach { readBean(type, it) }
    }

    fun readImports(source: KClass<*>) {
        source.annotations
            .mapNotNull { it as? Import ?: it.annotationClass.findAnnotation<Import>() }
            .flatMap { it.value.toList() }
            .forEach(::read)
    }

    private fun matches(element: KAnnotatedElement): Boolean =
        element.annotations
            .mapNotNull { it as? Conditional ?: it.annotationClass.findAnnotation<Conditional>() }
            .all { condition(it.value).matches(this, element) }

    private fun condition(type: KClass<out Condition>): Condition =
        objectOf(type) as Condition? ?: factory.invoke(constructorOf(type)) as Condition

    private fun readBean(owner: KClass<*>, function: KFunction<*>) {
        val explicit = function.findAnnotation<Bean>()!!.name
        val name = explicit.ifEmpty { nameOf(function, function.name) }

        factory.add(
            definition(name, function.returnType.jvmErasure, function) {
                factory.invoke(function, factory.get(owner.java))
            },
        )
    }

    private fun definition(name: String, type: KClass<*>, source: KAnnotatedElement, create: () -> Any) =
        BeanDefinition(
            name = name,
            type = type.javaObjectType,
            primary = source.hasAnnotation<Primary>(),
            order = source.findAnnotation<Order>()?.value ?: Int.MAX_VALUE,
            factory = create,
        )

    private fun nameOf(source: KAnnotatedElement, fallback: String) =
        source.findAnnotation<Qualifier>()?.value ?: fallback.replaceFirstChar { it.lowercase() }

    private fun create(type: KClass<*>, properties: ConfigurationProperties?): Any {
        if (properties != null) {
            return ConfigBinder.bind(type, section(properties), properties.prefix)
                .also { bound += Bound(type, properties, it) }
        }

        objectOf(type)?.let { return it }
        return factory.invoke(constructorOf(type))
    }

    /** Binds everything first, so that a bad file changes nothing. */
    fun reload() {
        val previous = current
        val previousFiles = files.toMap()
        try {
            current = Environment(configSource)
            files.clear()
            bound.map { it to ConfigBinder.bind(it.type, section(it.properties), it.properties.prefix) }
                .forEach { (old, fresh) -> copyMutableFields(fresh, old.instance) }
        } catch (e: Throwable) {
            current = previous
            files.clear()
            files.putAll(previousFiles)
            throw e
        }
    }

    private fun copyMutableFields(source: Any, target: Any) {
        generateSequence<Class<*>>(target.javaClass) { it.superclass }
            .flatMap { it.declaredFields.asSequence() }
            .filterNot { Modifier.isFinal(it.modifiers) || Modifier.isStatic(it.modifiers) }
            .forEach {
                it.isAccessible = true
                it.set(target, it.get(source))
            }
    }

    private fun objectOf(type: KClass<*>): Any? =
        try {
            type.objectInstance
        } catch (_: IllegalAccessException) {
            type.java.getDeclaredField("INSTANCE").apply { isAccessible = true }.get(null)
        }

    private fun section(properties: ConfigurationProperties): Map<*, *> {
        var section: Map<*, *> = if (properties.file == "config.yml" || properties.file == "application.yml") {
            environment.properties
        } else {
            files.getOrPut(properties.file) { configSource.load(properties.file) }
        }

        properties.prefix.split('.').filter { it.isNotEmpty() }.forEach { key ->
            val value = section[key] ?: return emptyMap<Any, Any>()
            section = value as? Map<*, *> ?: throw RedstoneException("Not a configuration section: ${properties.prefix}")
        }
        return section
    }
}
