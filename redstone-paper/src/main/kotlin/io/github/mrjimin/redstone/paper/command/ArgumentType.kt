package io.github.mrjimin.redstone.paper.command

import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.item.RedstoneItem
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.OfflinePlayer
import org.bukkit.enchantments.Enchantment
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.World
import java.time.Duration
import java.util.UUID
import kotlin.reflect.KClass

/** Converts command input. Register a component to add a type. */
interface ArgumentType<T : Any> {
    val type: KClass<T>
    fun parse(input: String): T?
    fun suggest(sender: CommandSender): List<String> = emptyList()
}

private class SimpleType<T : Any>(
    override val type: KClass<T>,
    private val suggestions: () -> List<String> = { emptyList() },
    private val parser: (String) -> T?,
) : ArgumentType<T> {
    override fun parse(input: String) = parser(input)
    override fun suggest(sender: CommandSender) = suggestions()
}

private val booleans =
    mapOf("true" to true, "false" to false, "on" to true, "off" to false, "켜기" to true, "끄기" to false)

private val materials by lazy {
    Material.entries.filterNot { it.name.startsWith("LEGACY_") }.map { it.name.lowercase() }
}

private fun enchantments() = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT)

internal val builtInTypes: List<ArgumentType<*>> = listOf(
    SimpleType(String::class) { it },
    SimpleType(Int::class) { it.toIntOrNull() },
    SimpleType(Long::class) { it.toLongOrNull() },
    SimpleType(Double::class) { it.toDoubleOrNull()?.takeIf(Double::isFinite) },
    SimpleType(Float::class) { it.toFloatOrNull()?.takeIf(Float::isFinite) },
    SimpleType(UUID::class) { runCatching { UUID.fromString(it) }.getOrNull() },
    SimpleType(World::class, { Bukkit.getWorlds().map { it.name } }) { Bukkit.getWorld(it) },
    SimpleType(Boolean::class, { booleans.keys.toList() }) { booleans[it.lowercase()] },
    SimpleType(Player::class, { Bukkit.getOnlinePlayers().map { it.name } }) { Bukkit.getPlayerExact(it) },
    SimpleType(OfflinePlayer::class, { Bukkit.getOnlinePlayers().map { it.name } }) {
        Bukkit.getPlayerExact(it) ?: Bukkit.getOfflinePlayerIfCached(it)
    },
    SimpleType(Material::class, { materials }) { Material.matchMaterial(it) },
    SimpleType(Enchantment::class, { enchantments().stream().map { it.key.key }.toList() }) { input ->
        NamespacedKey.fromString(input.lowercase())?.let { enchantments().get(it) }
    },
    SimpleType(Duration::class, { listOf("10s", "1m", "1h", "1d") }, ::parseDuration),
)

/** A registered item by its id. */
internal fun itemType(items: ItemRegistry): ArgumentType<*> =
    SimpleType(RedstoneItem::class, { items.ids.toList() }) { items[it] }

internal fun enumType(type: KClass<*>): ArgumentType<*> {
    val constants = type.java.enumConstants.map { it as Enum<*> }
    @Suppress("UNCHECKED_CAST")
    return SimpleType(type as KClass<Any>, { constants.map { it.name.lowercase() } }) { input ->
        constants.find { it.name.equals(input, ignoreCase = true) }
    }
}
