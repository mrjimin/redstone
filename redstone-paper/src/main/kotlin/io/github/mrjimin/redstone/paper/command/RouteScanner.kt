package io.github.mrjimin.redstone.paper.command

import io.github.mrjimin.redstone.paper.annotation.Execute
import io.github.mrjimin.redstone.paper.annotation.Confirm
import io.github.mrjimin.redstone.paper.annotation.Cooldown
import io.github.mrjimin.redstone.paper.annotation.Name
import io.github.mrjimin.redstone.paper.annotation.Permission
import io.github.mrjimin.redstone.paper.annotation.Suggest
import org.bukkit.command.CommandSender
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.isSubclassOf
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.isAccessible

internal class RouteScanner(types: List<ArgumentType<*>>) {
    private val types = types.associateBy { it.type }

    fun scan(controller: Any): List<CommandRoute> {
        val classPermission = controller::class.findAnnotation<Permission>()?.value

        return controller::class.memberFunctions.flatMap { function ->
            val mapping = function.findAnnotation<Execute>() ?: return@flatMap emptyList()
            function.isAccessible = true

            val senderType = function.valueParameters.firstOrNull()?.type?.classifier as? KClass<*>
            check(senderType != null && senderType.isSubclassOf(CommandSender::class)) {
                "${function.name}: the first parameter must be a CommandSender"
            }
            val arguments = function.valueParameters.drop(1).map { argument(controller, it) }
            check(arguments.dropLast(1).none { it.greedy }) { "${function.name}: @Greedy must be last" }

            val permissions = listOfNotNull(classPermission, function.findAnnotation<Permission>()?.value)
            val cooldown = function.findAnnotation<Cooldown>()?.seconds ?: 0
            val confirm = function.findAnnotation<Confirm>()?.seconds ?: 0

            mapping.value.toList().ifEmpty { listOf("") }.mapIndexed { index, path ->
                val words = path.split(" ").filter { it.isNotEmpty() }
                CommandRoute(controller, function, words, index == 0, permissions, senderType, arguments, cooldown, mapping.description, confirm)
            }
        }
    }

    private fun argument(controller: Any, parameter: KParameter): Argument {
        val kClass = parameter.type.classifier as KClass<*>
        val type = types[kClass]
            ?: if (kClass.java.isEnum) enumType(kClass) else error("Unsupported argument type: ${parameter.type}")

        val suggest = parameter.findAnnotation<Suggest>()
        val suggestions: (CommandSender) -> List<String> = when {
            suggest == null -> type::suggest
            suggest.from.isEmpty() -> suggest.values.toList().let { values -> { values } }
            else -> source(controller, suggest.from)
        }
        val name = parameter.findAnnotation<Name>()?.value ?: parameter.name.orEmpty()
        return Argument(parameter, name, type, suggestions)
    }

    private fun source(controller: Any, name: String): (CommandSender) -> List<String> {
        fun strings(value: Any?) = (value as Iterable<*>).map { it.toString() }

        controller::class.memberProperties.find { it.name == name }?.let { property ->
            property.isAccessible = true
            return { strings(property.getter.call(controller)) }
        }
        val function: KFunction<*> = controller::class.memberFunctions.find { it.name == name }
            ?: error("@Suggest source not found: $name")
        function.isAccessible = true

        return { sender ->
            strings(
                if (function.valueParameters.isEmpty()) function.call(controller)
                else function.call(controller, sender),
            )
        }
    }
}
