package io.github.mrjimin.redstone.paper

import io.github.mrjimin.redstone.ComponentScanner
import io.github.mrjimin.redstone.RedstoneContainer
import io.github.mrjimin.redstone.annotations.RedstoneApplication
import io.github.mrjimin.redstone.paper.command.CommandRegistrar
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

abstract class RedstonePlugin : JavaPlugin() {
    private val container = RedstoneContainer()

    final override fun onEnable() {
        check(javaClass.isAnnotationPresent(RedstoneApplication::class.java)) { "@RedstoneApplication 누락" }
        container.registerInstance(this, JavaPlugin::class)

        val components = container.load(ComponentScanner.scan(javaClass))
        container.start()

        components.filterIsInstance<Listener>()
            .forEach { server.pluginManager.registerEvents(it, this) }
        CommandRegistrar(this).register(components)
    }

    final override fun onDisable() {
        container.close { instance, error ->
            logger.log(Level.SEVERE, "종료 실패: ${instance::class.simpleName}", error)
        }
    }
}