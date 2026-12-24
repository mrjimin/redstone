package io.github.mrjimin.redstone.paper

import io.github.mrjimin.redstone.ComponentScanner
import io.github.mrjimin.redstone.RedstoneContainer
import io.github.mrjimin.redstone.annotations.RedstoneApplication
import io.github.mrjimin.redstone.paper.annotations.command.Command
import io.github.mrjimin.redstone.paper.command.ArgumentType
import io.github.mrjimin.redstone.paper.command.CommandHandler
import io.github.mrjimin.redstone.paper.command.defaultTypes
import io.github.mrjimin.redstone.paper.command.toNode
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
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
        registerCommands(components)
    }

    final override fun onDisable() {
        container.close { instance, error ->
            logger.log(Level.SEVERE, "종료 실패: ${instance::class.simpleName}", error)
        }
    }

    private fun registerCommands(components: List<Any>) {
        val types = defaultTypes + components.filterIsInstance<ArgumentType<*>>()
        val commands = components.mapNotNull { instance ->
            val info = instance.javaClass.getAnnotation(Command::class.java) ?: return@mapNotNull null
            info to CommandHandler(info.names.first(), instance, types)
        }

        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            commands.forEach { (info, handler) ->
                event.registrar().register(handler.toNode(info.names.first()), info.description, info.names.drop(1))
            }
        }
    }
}