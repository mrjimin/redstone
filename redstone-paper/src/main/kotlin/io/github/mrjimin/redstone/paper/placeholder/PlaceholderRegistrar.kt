package io.github.mrjimin.redstone.paper.placeholder

import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.paper.economy.Economy
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.stats.StatPlaceholders
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

internal class PlaceholderRegistrar(
    private val plugin: JavaPlugin,
    private val messages: Messages,
    private val economy: Economy,
) {
    private var unregister: (() -> Unit)? = null

    fun register(beans: List<Any>) {
        val placeholders = Placeholders(beans)
        // The texts of this plugin can use them without PlaceholderAPI.
        messages.local = { player, name -> local(placeholders, player, name) }

        if (plugin.server.pluginManager.getPlugin("PlaceholderAPI")?.isEnabled != true) {
            if (!Placeholders(beans.filterNot { it is StatPlaceholders }).isEmpty) {
                plugin.logger.info("PlaceholderAPI is not installed, so @Placeholder functions only work in this plugin")
            }
            return
        }
        try {
            unregister = registerExpansion(plugin, placeholders)
        } catch (e: LinkageError) {
            plugin.logger.log(Level.WARNING, "Could not reach PlaceholderAPI: declare it in serverDependencies", e)
        }
    }

    private fun local(placeholders: Placeholders, player: Player?, name: String): String? = when (name) {
        "player" -> player?.name
        "online" -> plugin.server.onlinePlayers.size.toString()
        "max_players" -> plugin.server.maxPlayers.toString()
        "ping" -> player?.ping?.toString()
        "world" -> player?.world?.name
        "money" -> player?.let { if (economy.isAvailable) economy.format(economy.balance(it)) else "-" }
        else -> {
            val prefix = "${plugin.name.lowercase()}_"
            when {
                name.startsWith(prefix, ignoreCase = true) -> placeholders.resolve(player, name.drop(prefix.length))
                name.startsWith("stats_") -> placeholders.resolve(player, name)
                else -> null
            }
        }
    }

    @PreDestroy
    fun close() {
        unregister?.invoke()
    }
}
