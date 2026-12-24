package io.github.mrjimin.redstone.paper.command

import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import kotlin.reflect.KClass

interface ArgumentType<T : Any> {
    val type: KClass<T>
    fun parse(input: String): T?
    fun suggest(sender: CommandSender): List<String> = emptyList()
}

internal fun <T : Any> argumentType(
    type: KClass<T>,
    suggestions: () -> List<String> = { emptyList() },
    parser: (String) -> T?,
): ArgumentType<T> = object : ArgumentType<T> {
    override val type = type
    override fun parse(input: String) = parser(input)
    override fun suggest(sender: CommandSender) = suggestions()
}

internal val defaultTypes: List<ArgumentType<*>> = listOf(
    argumentType(String::class) { it },
    argumentType(Int::class) { it.toIntOrNull() },
    argumentType(Long::class) { it.toLongOrNull() },
    argumentType(Double::class) { it.toDoubleOrNull() },
    argumentType(Boolean::class, { listOf("true", "false") }) { it.toBooleanStrictOrNull() },
    argumentType(Player::class, { Bukkit.getOnlinePlayers().map { it.name } }) { Bukkit.getPlayerExact(it) },
)