package io.github.mrjimin.redstone.paper.placeholder

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import org.bukkit.OfflinePlayer
import org.bukkit.plugin.java.JavaPlugin

/**
 * Registers the expansion and returns how to remove it. Everything that names a type of
 * PlaceholderAPI stays in this file: a class that does, even in a lambda, cannot be a bean
 * on a server without PlaceholderAPI.
 */
internal fun registerExpansion(plugin: JavaPlugin, placeholders: Placeholders): () -> Unit {
    val expansion = RedstoneExpansion(plugin, placeholders)
    expansion.register()
    return { expansion.unregister() }
}

private class RedstoneExpansion(
    private val plugin: JavaPlugin,
    private val placeholders: Placeholders,
) : PlaceholderExpansion() {
    override fun getIdentifier(): String = plugin.name.lowercase()

    override fun getAuthor(): String = plugin.pluginMeta.authors.joinToString().ifEmpty { plugin.name }

    override fun getVersion(): String = plugin.pluginMeta.version

    override fun persist(): Boolean = true

    override fun onRequest(player: OfflinePlayer?, params: String): String? = placeholders.resolve(player, params)
}
