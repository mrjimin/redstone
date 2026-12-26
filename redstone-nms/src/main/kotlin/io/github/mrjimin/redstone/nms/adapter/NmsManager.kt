package io.github.mrjimin.redstone.nms.adapter

import org.bukkit.plugin.java.JavaPlugin

/** Picks the [NmsAdapter] of the running server. */
class NmsManager(plugin: JavaPlugin) {
    /** Null when the plugin has no module for this server version. */
    val adapter: NmsAdapter? = load(plugin, plugin.server.minecraftVersion)

    private fun load(plugin: JavaPlugin, version: String): NmsAdapter? {
        val loader = NmsAdapter::class.java.classLoader
        val found = modules(version).firstNotNullOfOrNull { module ->
            try {
                val type = Class.forName("io.github.mrjimin.redstone.nms.$module.Adapter", true, loader)
                type.getDeclaredConstructor().newInstance() as NmsAdapter
            } catch (e: ClassNotFoundException) {
                null
            }
        }
        if (found == null) {
            plugin.logger.warning("redstone-nms does not support Minecraft $version: packet features are off")
        }
        return found
    }

    internal companion object {
        /** `26.3.1` uses its own module when there is one, and otherwise that of `26.3`. */
        fun modules(version: String): List<String> {
            val parts = version.substringBefore('-').split('.')
            return listOf(parts, parts.take(2)).map { "v" + it.joinToString("_") }.distinct()
        }
    }
}
