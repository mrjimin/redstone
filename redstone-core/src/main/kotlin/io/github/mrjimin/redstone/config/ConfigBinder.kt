package io.github.mrjimin.redstone.config

import io.github.mrjimin.redstone.RedstoneException
import io.github.mrjimin.redstone.beans.constructorOf
import kotlin.reflect.KClass
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import kotlin.reflect.KTypeProjection
import kotlin.reflect.full.createType
import kotlin.reflect.jvm.isAccessible
import kotlin.reflect.jvm.jvmErasure

internal object ConfigBinder {
    fun <T : Any> bind(type: KClass<T>, values: Map<*, *>, path: String = ""): T {
        if (type.java.isRecord) return bindRecord(type.java, values, path)
        val constructor = constructorOf(type)
        constructor.isAccessible = true

        val arguments = mutableMapOf<KParameter, Any?>()
        for (parameter in constructor.parameters) {
            val name = parameter.name
                ?: throw RedstoneException("Compile ${type.simpleName} with -parameters")
            val value = values[name] ?: values[kebab(name)]
            val key = join(path, kebab(name))
            when {
                value != null -> arguments[parameter] = convert(value, parameter.type, key)
                parameter.isOptional -> continue
                parameter.type.isMarkedNullable -> arguments[parameter] = null
                else -> throw RedstoneException("Missing configuration value: $key")
            }
        }
        return constructor.callBy(arguments)
    }

    /** kotlin-reflect cannot read record constructors with primitive components, so this uses Java reflection. */
    private fun <T : Any> bindRecord(type: Class<T>, values: Map<*, *>, path: String): T {
        val components = type.recordComponents
        val arguments = components.map { component ->
            val value = values[component.name] ?: values[kebab(component.name)]
            val key = join(path, kebab(component.name))
            if (value == null) throw RedstoneException("Missing configuration value: $key")
            convert(value, kotlinType(component.genericType), key)
        }
        val constructor = type.getDeclaredConstructor(*components.map { it.type }.toTypedArray())
        constructor.isAccessible = true
        return constructor.newInstance(*arguments.toTypedArray())
    }

    private fun kotlinType(type: Type): KType = when (type) {
        is Class<*> -> type.kotlin.createType()
        is ParameterizedType -> (type.rawType as Class<*>).kotlin.createType(
            type.actualTypeArguments.map { KTypeProjection.invariant(kotlinType(it)) },
        )
        else -> throw RedstoneException("Unsupported configuration type: $type")
    }

    /** Converts a single property for @Value. Text defaults are parsed to the parameter type. */
    fun value(value: Any, type: KType, key: String): Any {
        val target = type.jvmErasure
        val typed = if (value !is String || target == String::class) {
            value
        } else {
            when (target) {
                Int::class, Long::class -> value.toLongOrNull() ?: value
                Double::class, Float::class -> value.toDoubleOrNull() ?: value
                Boolean::class -> value.toBooleanStrictOrNull() ?: value
                else -> value
            }
        }
        val number = if (typed is Long && typed in Int.MIN_VALUE..Int.MAX_VALUE) typed.toInt() else typed
        return convert(if (target == String::class) number.toString() else number, type, key)
    }

    private fun convert(value: Any, type: KType, key: String): Any {
        val target = type.jvmErasure
        val result: Any? = when {
            // YAML reads `password: 1234` as a number.
            target == String::class -> value.takeIf { it is String || it is Number || it is Boolean }?.toString()
            target == Boolean::class -> value as? Boolean
            target == Int::class -> integer(value)?.takeIf { it in Int.MIN_VALUE..Int.MAX_VALUE }?.toInt()
            target == Long::class -> integer(value)
            target == Double::class -> (value as? Number)?.toDouble()
            target == Float::class -> (value as? Number)?.toFloat()
            target.java.isEnum -> target.java.enumConstants
                .find { (it as Enum<*>).name.equals(value.toString().replace('-', '_'), ignoreCase = true) }
            target == List::class -> (value as? List<*>)
                ?.mapIndexed { index, element -> convert(element, type, 0, "$key[$index]") }
            target == Set::class -> (value as? List<*>)
                ?.mapIndexed { index, element -> convert(element, type, 0, "$key[$index]") }?.toSet()
            target == Map::class -> (value as? Map<*, *>)?.entries
                ?.associate { (name, element) -> name.toString() to convert(element, type, 1, "$key.$name") }
            target.isData || target.java.isRecord -> (value as? Map<*, *>)?.let { bind(target, it, key) }
            else -> throw RedstoneException("Unsupported configuration type: $key")
        }
        return result ?: throw RedstoneException("Invalid configuration value: $key = $value")
    }

    private fun convert(element: Any?, container: KType, index: Int, key: String): Any {
        val type = container.arguments[index].type ?: throw RedstoneException("Unsupported configuration type: $key")
        return convert(element ?: throw RedstoneException("Empty configuration value: $key"), type, key)
    }

    private fun integer(value: Any): Long? = if (value is Int || value is Long) (value as Number).toLong() else null

    private fun kebab(name: String) = name.replace(Regex("[A-Z]")) { "-" + it.value.lowercase() }

    private fun join(path: String, name: String) = if (path.isEmpty()) name else "$path.$name"
}
