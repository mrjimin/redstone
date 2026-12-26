package io.github.mrjimin.redstone.paper.script

import io.github.mrjimin.redstone.paper.annotation.ScriptAction
import io.github.mrjimin.redstone.paper.annotation.ScriptRequirement
import io.github.mrjimin.redstone.paper.command.parseDuration
import io.github.mrjimin.redstone.paper.cooldown.Cooldowns
import io.github.mrjimin.redstone.paper.economy.Economy
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.menu.Menus
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.message.PlaceholderApi
import io.github.mrjimin.redstone.paper.screen.Screens
import io.github.mrjimin.redstone.paper.stats.StatPeriod
import io.github.mrjimin.redstone.paper.stats.Stats
import kotlinx.coroutines.delay
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.java.JavaPlugin
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil
import kotlin.reflect.full.findAnnotation

/** Reads and runs the scripts of items.yml and of the menus. */
internal class Scripts(
    private val plugin: JavaPlugin,
    private val messages: Messages,
    private val economy: Economy,
    private val screens: Screens,
    private val cooldowns: Cooldowns,
    private val stats: Stats,
) {
    lateinit var items: ItemRegistry
    lateinit var menus: Menus

    private val actions = mutableMapOf<String, RedstoneAction>()
    private val requirements = mutableMapOf<String, RedstoneRequirement>()
    private val running = ConcurrentHashMap.newKeySet<String>()
    private val placeholderApi = PlaceholderApi(plugin.logger)

    /** Collects the actions and requirements of the beans. */
    fun load(beans: List<Any>) {
        beans.forEach { bean ->
            val type = bean::class
            if (bean is RedstoneAction) {
                val name = checkNotNull(type.findAnnotation<ScriptAction>()) { "${type.simpleName} needs @ScriptAction" }.name
                check(name !in BUILT_IN_ACTIONS && actions.put(name, bean) == null) { "Action $name is already taken" }
            }
            if (bean is RedstoneRequirement) {
                val name = checkNotNull(type.findAnnotation<ScriptRequirement>()) {
                    "${type.simpleName} needs @ScriptRequirement"
                }.name
                check(name !in BUILT_IN_REQUIREMENTS && requirements.put(name, bean) == null) {
                    "Requirement $name is already taken"
                }
            }
        }
    }

    /** A list of actions, or a section with `require`, `actions`, `deny` and `cooldown`. */
    fun parse(value: Any?, defaultCooldown: Any? = null): Script {
        if (value !is ConfigurationSection) return script(emptyList(), lines(value), emptyList(), cooldown(defaultCooldown))
        val unknown = value.getKeys(false) - setOf("require", "actions", "deny", "cooldown")
        require(unknown.isEmpty()) { "unknown keys: ${unknown.joinToString()}" }
        return script(
            lines(value.get("require")),
            lines(value.get("actions")),
            lines(value.get("deny")),
            cooldown(value.get("cooldown") ?: defaultCooldown),
        )
    }

    fun requirements(value: Any?): List<CompiledRequirement> = lines(value).map(::requirement)

    fun actions(value: Any?): Script = script(emptyList(), lines(value), emptyList(), 0)

    /** False when the script was on cooldown, not allowed or stopped by an action. */
    suspend fun run(script: Script, key: String, context: ScriptContext): Boolean {
        if (script.cancels) context.cancel()
        val owner = context.player.uniqueId.toString()
        if (!running.add("$owner:$key")) return false
        try {
            val left = if (script.cooldown > 0) cooldowns.store.remaining(owner, key) else 0
            if (left > 0) {
                messages.send(context.player, "redstone.command.cooldown", "seconds" to ceil(left / 1000.0).toInt())
                return false
            }
            if (script.allows(context)) {
                cooldowns.store.start(owner, key, script.cooldown)
                if (runAll(script.actions, context)) return true
                cooldowns.store.reset(owner, key)
            }
            runAll(script.deny, context)
            return false
        } finally {
            running.remove("$owner:$key")
        }
    }

    private suspend fun runAll(steps: List<CompiledAction>, context: ScriptContext): Boolean {
        for (step in steps) {
            if (!context.player.isOnline) return true
            if (!step.run(context)) return false
        }
        return true
    }

    private fun script(require: List<String>, actions: List<String>, deny: List<String>, cooldown: Long) = Script(
        require.map(::requirement),
        actions.map(::action),
        deny.map(::action),
        cooldown,
        actions.any { parseStep(it).name == "cancel" },
    )

    private fun lines(value: Any?): List<String> = when (value) {
        null -> emptyList()
        is String -> listOf(value)
        is List<*> -> value.map {
            requireNotNull(it as? String) { "write '$it' in quotes, such as \"message: hello\"" }
        }
        else -> throw IllegalArgumentException("expected a list, but found $value")
    }

    /** Seconds, from `30` or `1m30s`. */
    private fun cooldown(value: Any?): Long = when (value) {
        null -> 0
        is Number -> value.toLong()
        else -> requireNotNull(parseDuration(value.toString())) { "'$value' is not a time such as 30s" }.seconds
    }

    private fun requirement(line: String): CompiledRequirement {
        val step = parseStep(line)
        val argument = step.argument
        require(argument.isNotEmpty()) { "'$line' needs a value" }
        val test: (ScriptContext) -> Boolean = when (step.name) {
            "permission" -> { context -> context.player.hasPermission(argument) }
            "world" -> { context -> context.player.world.name.equals(argument, ignoreCase = true) }
            "level" -> number(argument).let { level -> { context -> context.player.level >= level } }
            "chance" -> number(argument).let { percent -> { _ -> Math.random() * 100 < percent } }
            "money" -> number(argument).let { money ->
                { context -> economy.isAvailable && economy.has(context.player, money) }
            }
            "has-item" -> counted(argument).let { (id, amount) ->
                { context -> count(context.player, id) >= amount }
            }
            "stat" -> {
                val (stat, amount) = counted(argument)
                val test: (ScriptContext) -> Boolean =
                    { context -> stats.get(context.player, stat, StatPeriod.TOTAL) >= amount }
                test
            }
            "compare" -> parseComparison(argument).let { compare ->
                { context -> compare { placeholders(context, it) } }
            }
            else -> {
                val custom = requireNotNull(requirements[step.name]) { "unknown requirement: ${step.name}" }
                val test: (ScriptContext) -> Boolean = { context -> custom.test(context, argument) }
                test
            }
        }
        return CompiledRequirement(if (step.negated) { context -> !test(context) } else test)
    }

    private fun action(line: String): CompiledAction {
        val step = parseStep(line)
        val argument = step.argument
        require(!step.negated) { "'$line': only requirements can start with !" }
        require(argument.isNotEmpty() || step.name in WITHOUT_ARGUMENT) { "'$line' needs a value" }
        return when (step.name) {
            "cancel" -> always { it.cancel() }
            "close" -> always { it.player.closeInventory() }
            "message" -> always { context ->
                text(context.player, argument).forEach(context.player::sendMessage)
            }
            "broadcast" -> always { context ->
                plugin.server.onlinePlayers.forEach { viewer ->
                    messages.text(viewer, argument, mapOf("player" to context.player.name)).forEach(viewer::sendMessage)
                }
            }
            "actionbar" -> always { it.player.sendActionBar(text(it.player, argument).first()) }
            "title" -> {
                val title = argument.substringBefore('|').trim()
                val subtitle = argument.substringAfter('|', "").trim()
                always { context ->
                    screens.title(
                        context.player,
                        text(context.player, title).first(),
                        text(context.player, subtitle).first(),
                    )
                }
            }
            "sound" -> {
                val parts = argument.split(' ').filter { it.isNotEmpty() }
                val volume = parts.getOrNull(1)?.let(::number)?.toFloat() ?: 1f
                val pitch = parts.getOrNull(2)?.let(::number)?.toFloat() ?: 1f
                always { it.player.playSound(it.player.location, parts[0], volume, pitch) }
            }
            "command" -> always { it.player.performCommand(it.fill(argument)) }
            "console" -> always { plugin.server.dispatchCommand(plugin.server.consoleSender, it.fill(argument)) }
            "open" -> always { menus.open(it.player, argument) }
            "delay" -> {
                val millis = requireNotNull(parseDuration(argument)) { "'$argument' is not a time such as 2s" }.toMillis()
                CompiledAction { delay(millis); true }
            }
            "give" -> counted(argument).let { (id, amount) ->
                always { items.give(it.player, id, amount.toInt()) }
            }
            "take" -> counted(argument).let { (id, amount) ->
                CompiledAction({ count(it.player, id) >= amount }) { take(it.player, id, amount.toInt()) }
            }
            "give-money" -> number(argument).let { money ->
                CompiledAction({ economy.isAvailable }) { economy.deposit(it.player, money) }
            }
            "take-money" -> number(argument).let { money ->
                CompiledAction({ economy.isAvailable && economy.has(it.player, money) }) {
                    economy.withdraw(it.player, money)
                }
            }
            "add-stat" -> counted(argument).let { (stat, amount) ->
                always { stats.add(it.player, stat, amount) }
            }
            else -> {
                val custom = requireNotNull(actions[step.name]) { "unknown action: ${step.name}" }
                CompiledAction { custom.run(it, argument) }
            }
        }
    }

    private fun always(block: (ScriptContext) -> Unit) = CompiledAction { block(it); true }

    private fun text(player: Player, text: String) = messages.text(player, text, mapOf("player" to player.name))

    private fun placeholders(context: ScriptContext, text: String): String =
        PLACEHOLDER.replace(context.fill(text)) { placeholderApi.resolve(it.value, context.player) ?: it.value }

    private fun number(text: String): Double {
        val value = text.toDoubleOrNull()
        require(value != null && value.isFinite() && value >= 0) { "'$text' is not a positive number" }
        return value
    }

    /** `name` or `name amount`. */
    private fun counted(argument: String): Pair<String, Double> {
        val parts = argument.split(' ').filter { it.isNotEmpty() }
        require(parts.size in 1..2) { "'$argument' should be a name and an amount" }
        return parts[0] to (parts.getOrNull(1)?.let(::number) ?: 1.0)
    }

    private fun count(player: Player, id: String): Int =
        player.inventory.contents.filterNotNull().filter { items.of(it)?.id == id }.sumOf { it.amount }

    private fun take(player: Player, id: String, amount: Int): Boolean {
        if (count(player, id) < amount) return false
        var left = amount
        player.inventory.contents.forEachIndexed { slot, stack: ItemStack? ->
            if (left == 0 || stack == null || items.of(stack)?.id != id) return@forEachIndexed
            val taken = minOf(left, stack.amount)
            left -= taken
            stack.amount -= taken
            player.inventory.setItem(slot, stack.takeIf { it.amount > 0 })
        }
        return true
    }

    private companion object {
        val PLACEHOLDER = Regex("%[A-Za-z0-9-]+_[^%\\s]+%")
        val WITHOUT_ARGUMENT = setOf("cancel", "close")
        val BUILT_IN_ACTIONS = setOf(
            "cancel", "close", "message", "broadcast", "actionbar", "title", "sound", "command", "console", "open",
            "delay", "give", "take", "give-money", "take-money", "add-stat",
        )
        val BUILT_IN_REQUIREMENTS = setOf(
            "permission", "world", "level", "chance", "money", "has-item", "stat", "compare",
        )
    }
}
