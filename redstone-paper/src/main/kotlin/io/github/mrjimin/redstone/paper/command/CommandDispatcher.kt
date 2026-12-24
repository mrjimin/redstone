package io.github.mrjimin.redstone.paper.command

import org.bukkit.command.CommandSender
import org.bukkit.command.ConsoleCommandSender
import org.bukkit.entity.Player
import java.lang.reflect.InvocationTargetException
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.instanceParameter
import kotlin.reflect.full.isSubclassOf
import kotlin.reflect.full.valueParameters
import kotlin.math.ceil

internal class CommandDispatcher(
    private val label: String,
    private val routes: List<CommandRoute>,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val readyAt = mutableMapOf<Pair<String, KFunction<*>>, Long>()

    fun execute(sender: CommandSender, args: List<String>) {
        val matched = routes.filter { it.matches(args, it.path.size) }
        val longest = matched.maxOfOrNull { it.path.size } ?: return help(sender)
        val candidates = matched.filter { it.path.size == longest }
        val route = candidates.find { it.accepts(sender) } ?: candidates.first()

        try {
            run(route, sender, args.drop(route.path.size))
        } catch (e: CommandException) {
            sender.sendMessage(e.message.orEmpty())
        }
    }

    private fun run(route: CommandRoute, sender: CommandSender, inputs: List<String>) {
        if (!route.allows(sender)) fail("권한이 없어요.")
        if (!route.accepts(sender)) fail(senderError(route))

        val key = sender.name to route.function
        val remaining = (readyAt[key] ?: 0) - clock()
        if (remaining > 0) fail("${ceil(remaining / 1000.0).toInt()}초 뒤에 다시 사용할 수 있어요.")

        val values = bind(route, sender, inputs)
        try {
            route.function.callBy(values)
        } catch (e: InvocationTargetException) {
            throw e.targetException as? CommandException ?: e
        }
        if (route.cooldown > 0) readyAt[key] = clock() + route.cooldown * 1000L
    }

    private fun bind(route: CommandRoute, sender: CommandSender, inputs: List<String>): Map<KParameter, Any?> {
        val values = mutableMapOf<KParameter, Any?>(
            route.function.instanceParameter!! to route.instance,
            route.function.valueParameters.first() to sender,
        )
        var index = 0
        for (argument in route.arguments) {
            if (index >= inputs.size) {
                if (argument.parameter.isOptional) continue
                fail(usage(route))
            }
            val input = if (argument.greedy) {
                inputs.drop(index).joinToString(" ").also { index = inputs.size }
            } else {
                inputs[index++]
            }
            val value = argument.type.parse(input) ?: fail("잘못된 값: $input")
            argument.range?.let { range ->
                val number = (value as Number).toDouble()
                if (number < range.min || number > range.max) fail("${argument.name}: ${range.min}~${range.max}")
            }
            values[argument.parameter] = value
        }
        if (index < inputs.size) fail(usage(route))
        return values
    }

    fun suggest(sender: CommandSender, args: List<String>): List<String> {
        val index = args.lastIndex
        return routes.filter { it.usableBy(sender) }
            .flatMap { route ->
                when {
                    index < route.path.size ->
                        if (route.matches(args, index)) listOf(route.path[index]) else emptyList()
                    route.matches(args, route.path.size) ->
                        route.arguments.getOrNull(index - route.path.size)?.suggestions?.invoke(sender).orEmpty()
                    else -> emptyList()
                }
            }
            .distinct()
            .filter { it.startsWith(args[index], ignoreCase = true) }
    }

    fun visible(sender: CommandSender, prefix: List<String> = emptyList()) =
        routes.any { it.path.take(prefix.size) == prefix && it.usableBy(sender) }

    fun children(prefix: List<String>) = routes.map { it.path }
        .filter { it.size > prefix.size && it.take(prefix.size) == prefix }
        .map { it[prefix.size] }
        .distinct()

    fun hint(path: List<String>): String? = routes
        .find { it.path == path && it.arguments.isNotEmpty() }
        ?.arguments
        ?.joinToString(" ") { if (it.parameter.isOptional) "${it.name}?" else it.name }

    private fun help(sender: CommandSender) =
        routes.filter { it.primary && it.usableBy(sender) }.forEach { sender.sendMessage(usage(it)) }

    private fun usage(route: CommandRoute): String {
        val arguments = route.arguments.map {
            if (it.parameter.isOptional) "[${it.name}]" else "<${it.name}>"
        }
        return buildList {
            addAll(listOf("/${this@CommandDispatcher.label}"))
            addAll(route.path)
            addAll(arguments)
        }.joinToString(" ")
    }

    private fun senderError(route: CommandRoute) = when {
        route.senderType.isSubclassOf(Player::class) -> "플레이어만 사용할 수 있어요."
        route.senderType.isSubclassOf(ConsoleCommandSender::class) -> "콘솔에서만 사용할 수 있어요."
        else -> "이 대상은 사용할 수 없어요."
    }

    private fun CommandRoute.matches(args: List<String>, length: Int) =
        args.size >= length && (0 until length).all { path[it].equals(args[it], ignoreCase = true) }

    private fun CommandRoute.allows(sender: CommandSender) = permissions.all { sender.hasPermission(it) }
    private fun CommandRoute.accepts(sender: CommandSender) = senderType.isInstance(sender)
    private fun CommandRoute.usableBy(sender: CommandSender) = allows(sender) && accepts(sender)

    private fun fail(message: String): Nothing = throw CommandException(message)
}