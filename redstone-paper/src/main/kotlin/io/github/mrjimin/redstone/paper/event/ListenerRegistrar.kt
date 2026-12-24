package io.github.mrjimin.redstone.paper.event

import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin

internal class ListenerRegistrar(private val plugin: JavaPlugin) {
    fun register(beans: List<Any>) {
        beans.filterIsInstance<Listener>()
            .forEach { plugin.server.pluginManager.registerEvents(it, plugin) }
    }
}
