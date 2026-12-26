package io.github.mrjimin.redstone.paper.command

import io.github.mrjimin.redstone.paper.cooldown.CooldownStore
import io.github.mrjimin.redstone.paper.error.ErrorContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.bukkit.command.CommandSender
import org.bukkit.command.ConsoleCommandSender
import org.bukkit.entity.Player
import java.lang.reflect.InvocationTargetException
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.callSuspendBy
import kotlin.reflect.full.instanceParameter
import kotlin.reflect.full.isSubclassOf
import kotlin.reflect.full.valueParameters
import kotlin.math.ceil

internal class CommandDispatcher(
    private val label: String,
    private val routes: List<CommandRoute>,
    private val reply: CommandReply,
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
    private val onError: (Throwable, ErrorContext) -> Boolean = { _, _ -> false },
    private val describe: (CommandSender, String) -> String = { _, text -> text },
    private val dispatcher: (CommandSender) -> CoroutineContext = { EmptyCoroutineContext },
    private val cooldowns: CooldownStore = CooldownStore(null, clock),
) {
    private val pending = mutableMapOf<Pair<String, KFunction<*>>, Pair<List<String>, Long>>()

    fun execute(sender: CommandSender, args: List<String>) {
        val matched = routes.filter { it.matches(args, it.path.size) }
        val longest = matched.maxOfOrNull { it.path.size } ?: return help(sender)
        val candidates = matched.filter { it.path.size == longest }
        val route = candidates.find { it.accepts(sender) } ?: candidates.first()

        try {
            run(route, sender, args.drop(route.path.size))
        } catch (e: Rejected) {
            reply.send(sender, e.key, e.values)
        } catch (e: CommandException) {
            sender.sendMessage(e.component)
        } catch (e: Exception) {
            if (!onError(e, context(route, sender))) throw e
        }
    }

    private fun context(route: CommandRoute, sender: CommandSender) =
        ErrorContext("${route.instance::class.simpleName}.${route.function.name}", sender)

    private fun run(route: CommandRoute, sender: CommandSender, inputs: List<String>) {
        if (!route.allows(sender)) reject("no-permission")
        if (!route.accepts(sender)) reject(senderError(route))

        val key = sender.name to route.function
        val remaining = cooldowns.remaining(sender.name, cooldownKey(route))
        if (remaining > 0) reject("cooldown", "seconds" to ceil(remaining / 1000.0).toInt())

        val values = bind(route, sender, inputs)
        if (route.confirm > 0 && !confirmed(key, route, inputs)) {
            return reply.send(sender, "confirm", mapOf("seconds" to route.confirm))
        }
        if (route.function.isSuspend) {
            startCooldown(sender, route)
            scope.launch(dispatcher(sender)) { invokeSuspending(route, sender, values) }
        } else {
            unwrap { route.function.callBy(values) }
            startCooldown(sender, route)
        }
    }

    /** True when the same input was typed a short time ago. */
    private fun confirmed(key: Pair<String, KFunction<*>>, route: CommandRoute, inputs: List<String>): Boolean {
        val earlier = pending.remove(key)
        if (earlier != null && earlier.first == inputs && clock() < earlier.second) return true
        pending[key] = inputs to clock() + route.confirm * 1000L
        return false
    }

    private suspend fun invokeSuspending(
        route: CommandRoute,
        sender: CommandSender,
        values: Map<KParameter, Any?>,
    ) {
        try {
            unwrap { route.function.callSuspendBy(values) }
        } catch (e: CommandException) {
            cooldowns.reset(sender.name, cooldownKey(route))
            sender.sendMessage(e.component)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!onError(e, context(route, sender))) throw e
        }
    }

    private fun startCooldown(sender: CommandSender, route: CommandRoute) =
        cooldowns.start(sender.name, cooldownKey(route), route.cooldown.toLong())

    private fun cooldownKey(route: CommandRoute) = "command:${route.function}"

    private inline fun unwrap(block: () -> Unit) {
        try {
            block()
        } catch (e: InvocationTargetException) {
            throw e.targetException
        }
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
                reject("usage", "usage" to usage(route))
            }
            val input = if (argument.greedy) {
                inputs.drop(index).joinToString(" ").also { index = inputs.size }
            } else {
                inputs[index++]
            }
            val value = argument.type.parse(input) ?: reject("invalid-argument", "input" to input)
            argument.range?.let { range ->
                val number = (value as Number).toDouble()
                if (number < range.min || number > range.max) reject("out-of-range", "name" to argument.name, "min" to range.min, "max" to range.max)
            }
            values[argument.parameter] = value
        }
        if (index < inputs.size) reject("usage", "usage" to usage(route))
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
        routes.filter { it.primary && it.usableBy(sender) }.forEach {
            val description = if (it.description.isEmpty()) "" else " - ${describe(sender, it.description)}"
            reply.send(sender, "usage", mapOf("usage" to usage(it) + description))
        }

    private fun usage(route: CommandRoute): String {
        val arguments = route.arguments.map {
            if (it.parameter.isOptional) "[${it.name}]" else "<${it.name}>"
        }
        return buildList {
            add("/${this@CommandDispatcher.label}")
            addAll(route.path)
            addAll(arguments)
        }.joinToString(" ")
    }

    private fun senderError(route: CommandRoute) = when {
        route.senderType.isSubclassOf(Player::class) -> "players-only"
        route.senderType.isSubclassOf(ConsoleCommandSender::class) -> "console-only"
        else -> "unsupported-sender"
    }

    private fun CommandRoute.matches(args: List<String>, length: Int) =
        args.size >= length && (0 until length).all { path[it].equals(args[it], ignoreCase = true) }

    private fun CommandRoute.allows(sender: CommandSender) = permissions.all { sender.hasPermission(it) }
    private fun CommandRoute.accepts(sender: CommandSender) = senderType.isInstance(sender)
    private fun CommandRoute.usableBy(sender: CommandSender) = allows(sender) && accepts(sender)

    private fun reject(key: String, vararg values: Pair<String, Any>): Nothing = throw Rejected(key, values.toMap())

    private class Rejected(val key: String, val values: Map<String, Any>) : RuntimeException()
}
