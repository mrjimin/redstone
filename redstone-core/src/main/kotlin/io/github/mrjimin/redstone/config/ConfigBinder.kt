package io.github.mrjimin.redstone.config

import io.github.mrjimin.redstone.RedstoneException
import kotlin.reflect.KClass
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.isAccessible
import kotlin.reflect.jvm.jvmErasure

internal object ConfigBinder {
    fun <T : Any> bind(type: KClass<T>, values: Map<*, *>, path: String = ""): T {
        val constructor = type.primaryConstructor ?: throw RedstoneException("No primary constructor: ${type.simpleName}")
        constructor.isAccessible = true

        val arguments = mutableMapOf<KParameter, Any?>()
        for (parameter in constructor.parameters) {
            val name = parameter.name!!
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

    private fun convert(value: Any, type: KType, key: String): Any {
        val target = type.jvmErasure
        val result: Any? = when {
            target == String::class -> value as? String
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
            target.isData -> (value as? Map<*, *>)?.let { bind(target, it, key) }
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
