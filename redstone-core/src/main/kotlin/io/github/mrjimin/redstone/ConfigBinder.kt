package io.github.mrjimin.redstone

import kotlin.reflect.KClass
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.isAccessible

object ConfigBinder {
    fun <T : Any> bind(type: KClass<T>, values: Map<*, *>, path: String = ""): T {
        val constructor = type.primaryConstructor ?: error("생성자 없음: ${type.simpleName}")
        constructor.isAccessible = true

        val arguments = mutableMapOf<KParameter, Any?>()
        for (parameter in constructor.parameters) {
            val name = parameter.name!!
            val value = values[name] ?: values[name.replace(Regex("[A-Z]")) { "-" + it.value.lowercase() }]
            val key = if (path.isEmpty()) name else "$path.$name"

            when {
                value != null -> arguments[parameter] = convert(value, parameter.type, key)
                parameter.isOptional -> continue
                parameter.type.isMarkedNullable -> arguments[parameter] = null
                else -> error("설정 없음: $key")
            }
        }
        return constructor.callBy(arguments)
    }

    private fun convert(value: Any, type: KType, key: String): Any {
        val target = type.classifier as KClass<*>
        val result: Any? = when {
            target == String::class -> value as? String
            target == Boolean::class -> value as? Boolean
            target == Int::class -> (value as? Number)
                ?.takeIf { it is Int || it is Long }
                ?.toLong()
                ?.takeIf { it in Int.MIN_VALUE..Int.MAX_VALUE }
                ?.toInt()
            target == Long::class -> (value as? Number)?.takeIf { it is Int || it is Long }?.toLong()
            target == Double::class -> (value as? Number)?.toDouble()
            target.java.isEnum -> target.java.enumConstants
                .find { (it as Enum<*>).name.equals(value.toString(), ignoreCase = true) }
            target == List::class -> {
                val elementType = type.arguments.first().type ?: error("지원하지 않는 목록: $key")
                (value as? List<*>)?.mapIndexed { index, element ->
                    convert(element ?: error("빈 값: $key[$index]"), elementType, "$key[$index]")
                }
            }
            target.isData -> (value as? Map<*, *>)?.let { bind(target, it, key) }
            else -> error("지원하지 않는 설정 타입: $key")
        }
        return result ?: error("설정 타입 오류: $key = $value")
    }
}