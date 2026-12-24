package io.github.mrjimin.redstone.paper.command

import io.github.mrjimin.redstone.paper.annotations.command.Greedy
import io.github.mrjimin.redstone.paper.annotations.command.Name
import io.github.mrjimin.redstone.paper.annotations.command.Permission
import io.github.mrjimin.redstone.paper.annotations.command.Subcommand
import io.github.mrjimin.redstone.paper.annotations.command.Suggest
import io.github.mrjimin.redstone.paper.annotations.command.TabComplete
import org.bukkit.command.CommandSender
import org.bukkit.command.ConsoleCommandSender
import org.bukkit.entity.Player
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.instanceParameter
import kotlin.reflect.full.isSubclassOf
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.isAccessible

internal class CommandHandler(
    private val label: String,
    private val instance: Any,
    types: List<ArgumentType<*>>,
) {
    private class Route(
        val function: KFunction<*>,
        val path: List<String>,
        val primary: Boolean,
        val permissions: List<String>,
        val sender: KParameter,
        val arguments: List<KParameter>,
    )

    private val types: Map<KClass<*>, ArgumentType<*>> = types.associateBy { it.type }

    private val functions = instance::class.memberFunctions.onEach { it.isAccessible = true }

    private val routes: List<Route> = functions.flatMap { function ->
        val sub = function.findAnnotation<Subcommand>() ?: return@flatMap emptyList()

        val sender = function.valueParameters.firstOrNull()
        check(sender != null && sender.classOf().isSubclassOf(CommandSender::class)) {
            "첫 파라미터는 sender: ${function.name}"
        }
        val arguments = function.valueParameters.drop(1)
        arguments.forEachIndexed { index, parameter ->
            check(parameter.classOf() in this.types) { "지원하지 않는 타입: ${parameter.type}" }
            check(!parameter.hasAnnotation<Greedy>() || index == arguments.lastIndex) {
                "@Greedy는 마지막에만: ${function.name}"
            }
            parameter.findAnnotation<TabComplete>()?.let { tab ->
                check(functions.any { it.name == tab.function }) { "자동완성 함수 없음: ${tab.function}" }
            }
        }
        val permissions = listOfNotNull(
            instance::class.findAnnotation<Permission>()?.value,
            function.findAnnotation<Permission>()?.value,
        )
        val paths = sub.paths.toList().ifEmpty { listOf("") }

        paths.mapIndexed { index, path ->
            Route(function, path.split(" ").filter { it.isNotEmpty() }, index == 0, permissions, sender, arguments)
        }
    }

    fun visible(sender: CommandSender) = routes.any { usable(sender, it) }

    fun execute(sender: CommandSender, args: List<String>) {
        val route = routes.filter { matches(it, args, it.path.size) }.maxByOrNull { it.path.size }
            ?: return help(sender)

        if (!allowed(sender, route)) return sender.sendMessage("권한이 없어요.")
        if (!route.sender.classOf().isInstance(sender)) return sender.sendMessage(senderError(route))

        val values = mutableMapOf<KParameter, Any?>(
            route.function.instanceParameter!! to instance,
            route.sender to sender,
        )
        var index = route.path.size
        for (parameter in route.arguments) {
            if (index >= args.size) {
                if (parameter.isOptional) continue
                return usage(sender, route)
            }
            val input = if (parameter.hasAnnotation<Greedy>()) {
                args.drop(index).joinToString(" ").also { index = args.size }
            } else {
                args[index++]
            }
            values[parameter] = types.getValue(parameter.classOf()).parse(input)
                ?: return sender.sendMessage("잘못된 값: $input")
        }
        if (index < args.size) return usage(sender, route)

        route.function.callBy(values)
    }

    fun suggest(sender: CommandSender, args: List<String>): List<String> {
        val index = args.lastIndex
        return routes.filter { usable(sender, it) }
            .flatMap { route ->
                when {
                    index < route.path.size ->
                        if (matches(route, args, index)) listOf(route.path[index]) else emptyList()
                    matches(route, args, route.path.size) ->
                        route.arguments.getOrNull(index - route.path.size)
                            ?.let { complete(sender, it) }
                            .orEmpty()
                    else -> emptyList()
                }
            }
            .distinct()
            .filter { it.startsWith(args[index], ignoreCase = true) }
    }

    private fun complete(sender: CommandSender, parameter: KParameter): List<String> {
        parameter.findAnnotation<Suggest>()?.let { return it.values.toList() }
        parameter.findAnnotation<TabComplete>()?.let { tab ->
            val function = functions.first { it.name == tab.function }
            return (function.call(instance, sender) as Iterable<*>).map { it.toString() }
        }
        return types.getValue(parameter.classOf()).suggest(sender)
    }

    private fun matches(route: Route, args: List<String>, length: Int) =
        args.size >= length && (0 until length).all { route.path[it].equals(args[it], ignoreCase = true) }

    private fun allowed(sender: CommandSender, route: Route) =
        route.permissions.all { sender.hasPermission(it) }

    private fun usable(sender: CommandSender, route: Route) =
        allowed(sender, route) && route.sender.classOf().isInstance(sender)

    private fun senderError(route: Route) = when {
        route.sender.classOf().isSubclassOf(Player::class) -> "플레이어만 사용할 수 있어요."
        route.sender.classOf().isSubclassOf(ConsoleCommandSender::class) -> "콘솔에서만 사용할 수 있어요."
        else -> "이 대상은 사용할 수 없어요."
    }

    private fun help(sender: CommandSender) =
        routes.filter { it.primary && usable(sender, it) }.forEach { usage(sender, it) }

    private fun usage(sender: CommandSender, route: Route) {
        val arguments = route.arguments.map {
            val name = it.findAnnotation<Name>()?.value ?: it.name
            if (it.isOptional) "[$name]" else "<$name>"
        }
        sender.sendMessage(buildList {
            addAll(listOf("/${this@CommandHandler.label}"))
            addAll(route.path)
            addAll(arguments)
        }.joinToString(" "))
    }

    private fun KParameter.classOf() = type.classifier as KClass<*>
}