package io.github.mrjimin.redstone.paper.placeholder

import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.paper.stats.StatPlaceholders
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

internal class PlaceholderRegistrar(private val plugin: JavaPlugin) {
    private var unregister: (() -> Unit)? = null

    fun register(beans: List<Any>) {
        val placeholders = Placeholders(beans)
        if (placeholders.isEmpty) return
        if (plugin.server.pluginManager.getPlugin("PlaceholderAPI")?.isEnabled != true) {
            if (!Placeholders(beans.filterNot { it is StatPlaceholders }).isEmpty) {
                plugin.logger.info("PlaceholderAPI is not installed, so @Placeholder functions are not used")
            }
            return
        }
        try {
            unregister = registerExpansion(plugin, placeholders)
        } catch (e: LinkageError) {
            plugin.logger.log(Level.WARNING, "Could not reach PlaceholderAPI: declare it in serverDependencies", e)
        }
    }

    @PreDestroy
    fun close() {
        unregister?.invoke()
    }
}
