package io.github.mrjimin.redstone.paper.command

import io.github.mrjimin.redstone.paper.command.annotation.Cooldown
import io.github.mrjimin.redstone.paper.command.annotation.Greedy
import io.github.mrjimin.redstone.paper.command.annotation.Mapping
import io.github.mrjimin.redstone.paper.command.annotation.Permission
import io.github.mrjimin.redstone.paper.command.annotation.Range
import io.github.mrjimin.redstone.paper.command.annotation.Suggest
import org.bukkit.command.CommandSender
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.isSubclassOf
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.isAccessible

internal class Argument(
    val parameter: KParameter,
    val type: ArgumentType<*>,
    val suggestions: (CommandSender) -> List<String>,
) {
    val greedy = parameter.hasAnnotation<Greedy>()
    val range = parameter.findAnnotation<Range>()
    val name = parameter.name.orEmpty()
}

internal class CommandRoute(
    val instance: Any,
    val function: KFunction<*>,
    val path: List<String>,
    val primary: Boolean,
    val permissions: List<String>,
    val senderType: KClass<*>,
    val arguments: List<Argument>,
    val cooldown: Int,
)

internal fun scanRoutes(instance: Any, types: List<ArgumentType<*>>): List<CommandRoute> {
    val typeMap = types.associateBy { it.type }
    val functions = instance::class.memberFunctions.onEach { it.isAccessible = true }

    fun source(name: String): (CommandSender) -> Any? {
        instance::class.memberProperties.find { it.name == name }?.let { property ->
            property.isAccessible = true
            return { property.getter.call(instance) }
        }
        val function = functions.find { it.name == name } ?: error("제안 대상 없음: $name")
        return { sender ->
            if (function.valueParameters.isEmpty()) function.call(instance)
            else function.call(instance, sender)
        }
    }

    fun argument(parameter: KParameter): Argument {
        val kClass = parameter.type.classifier as KClass<*>
        val type = typeMap[kClass]
            ?: if (kClass.java.isEnum) enumType(kClass) else error("지원하지 않는 타입: ${parameter.type}")
        val suggest = parameter.findAnnotation<Suggest>()
        val suggestions: (CommandSender) -> List<String> = when {
            suggest == null -> type::suggest
            suggest.from.isEmpty() -> suggest.values.toList().let { values -> { values } }
            else -> source(suggest.from).let { read ->
                { sender -> (read(sender) as Iterable<*>).map { it.toString() } }
            }
        }
        return Argument(parameter, type, suggestions)
    }

    val classPermission = instance::class.findAnnotation<Permission>()?.value

    return functions.flatMap { function ->
        val mapping = function.findAnnotation<Mapping>() ?: return@flatMap emptyList()

        val senderType = function.valueParameters.firstOrNull()?.type?.classifier as? KClass<*>
        check(senderType != null && senderType.isSubclassOf(CommandSender::class)) {
            "첫 파라미터는 sender: ${function.name}"
        }
        val arguments = function.valueParameters.drop(1).map(::argument)
        check(arguments.dropLast(1).none { it.greedy }) { "@Greedy는 마지막에만: ${function.name}" }

        val permissions = listOfNotNull(classPermission, function.findAnnotation<Permission>()?.value)
        val cooldown = function.findAnnotation<Cooldown>()?.seconds ?: 0

        mapping.paths.toList().ifEmpty { listOf("") }.mapIndexed { index, path ->
            val words = path.split(" ").filter { it.isNotEmpty() }
            CommandRoute(instance, function, words, index == 0, permissions, senderType, arguments, cooldown)
        }
    }
}