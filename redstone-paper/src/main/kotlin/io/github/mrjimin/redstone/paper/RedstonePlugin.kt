package io.github.mrjimin.redstone.paper

import io.github.mrjimin.redstone.ComponentScanner
import io.github.mrjimin.redstone.RedstoneContainer
import io.github.mrjimin.redstone.annotations.RedstoneApplication
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin

abstract class RedstonePlugin : JavaPlugin() {
    private val container = RedstoneContainer()

    final override fun onEnable() {
        check(javaClass.isAnnotationPresent(RedstoneApplication::class.java))
        container.registerInstance(this)

        ComponentScanner.scan(javaClass).forEach { type ->
            val instance = container.get(type)
            if (instance is Listener) server.pluginManager.registerEvents(instance, this)
        }
        onStart()
    }

    open fun onStart() {}
}