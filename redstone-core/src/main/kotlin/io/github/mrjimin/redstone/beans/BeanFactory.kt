package io.github.mrjimin.redstone.beans

import io.github.mrjimin.redstone.RedstoneException
import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.annotation.Value
import java.lang.reflect.InvocationTargetException
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.jvm.isAccessible
import kotlin.reflect.jvm.jvmErasure

internal class BeanFactory {
    private val definitions = mutableListOf<BeanDefinition>()
    private val creating = LinkedHashSet<BeanDefinition>()
    private val lifecycle = BeanLifecycle()
    private val processors = mutableListOf<BeanPostProcessor>()
    var values: (KParameter, String) -> Any? = { _, _ -> null }

    fun add(definition: BeanDefinition) {
        definitions += definition
    }

    fun addSingleton(name: String, instance: Any) {
        add(BeanDefinition(name, instance.javaClass, external = true) { instance }.also { it.instance = instance })
        lifecycle.ignore(instance)
    }

    fun createAll() {
        definitions.filter { BeanPostProcessor::class.java.isAssignableFrom(it.type) }
            .forEach { processors += create(it) as BeanPostProcessor }
        definitions.forEach(::create)
    }

    fun has(type: Class<*>): Boolean = candidates(type).isNotEmpty()

    fun get(type: Class<*>, name: String? = null): Any =
        find(type, name)?.let(::create) ?: throw RedstoneException("No bean found: ${name ?: type.simpleName}")

    fun getAll(type: Class<*>): List<Any> = candidates(type).sortedBy { it.order }.map(::create)

    fun managedBeans(): List<Any> = definitions.filterNot { it.external }.sortedBy { it.order }.map(::create)

    fun invoke(function: KFunction<*>, receiver: Any? = null): Any {
        function.isAccessible = true
        val arguments = mutableMapOf<KParameter, Any?>()

        for (parameter in function.parameters) {
            if (parameter.kind == KParameter.Kind.INSTANCE) {
                arguments[parameter] = receiver
                continue
            }
            val property = parameter.findAnnotation<Value>()
            if (property != null) {
                val value = values(parameter, property.value)
                if (value != null) arguments[parameter] = value
                else if (parameter.isOptional) continue
                else if (parameter.type.isMarkedNullable) arguments[parameter] = null
                else throw RedstoneException("Missing property: ${property.value}")
                continue
            }
            val type = parameter.type.jvmErasure.javaObjectType
            if (type == List::class.java) {
                val element = parameter.type.arguments.first().type
                    ?: throw RedstoneException("Unknown list element type: ${parameter.name}")
                arguments[parameter] = getAll(element.jvmErasure.javaObjectType)
                continue
            }
            val qualifier = parameter.findAnnotation<Qualifier>()?.value
            val found = find(type, qualifier, parameter.name)
            when {
                found != null -> arguments[parameter] = create(found)
                parameter.isOptional -> continue
                parameter.type.isMarkedNullable -> arguments[parameter] = null
                else -> throw RedstoneException("No bean of type ${type.simpleName} for parameter ${parameter.name} of ${function.name}")
            }
        }

        return try {
            function.callBy(arguments) ?: throw RedstoneException("${function.name} returned null")
        } catch (e: InvocationTargetException) {
            throw RedstoneException("Failed to create a bean with ${function.name}", e.targetException)
        }
    }

    fun destroy(onError: (Any, Throwable) -> Unit) {
        lifecycle.destroy(onError)
        definitions.clear()
    }

    private fun candidates(type: Class<*>) = definitions.filter { type.isAssignableFrom(it.type) }

    private fun find(type: Class<*>, qualifier: String?, fallback: String? = null): BeanDefinition? {
        val all = candidates(type)
        val matched = if (qualifier == null) all else all.filter { it.name == qualifier }
        if (matched.size <= 1) return matched.singleOrNull()

        return matched.singleOrNull { it.primary }
            ?: matched.singleOrNull { it.name == fallback }
            ?: throw RedstoneException(
                "Several beans of type ${type.simpleName}: ${matched.map { it.name }}. Use @Primary or @Qualifier.",
            )
    }

    private fun create(definition: BeanDefinition): Any {
        definition.instance?.let { return it }

        if (!creating.add(definition)) {
            val chain = (creating.dropWhile { it != definition } + definition).joinToString(" -> ") { it.name }
            throw RedstoneException("Circular dependency: $chain")
        }
        try {
            val instance = definition.factory()
            processors.forEach { it.process(instance) }
            lifecycle.initialize(instance)
            definition.instance = instance
            return instance
        } finally {
            creating -= definition
        }
    }
}
