package io.github.mrjimin.redstone.paper

import io.github.mrjimin.redstone.ComponentScanner
import io.github.mrjimin.redstone.ConfigBinder
import io.github.mrjimin.redstone.RedstoneContainer
import io.github.mrjimin.redstone.annotation.Configuration
import io.github.mrjimin.redstone.annotation.RedstoneApplication
import io.github.mrjimin.redstone.paper.command.CommandRegistrar
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.github.mrjimin.redstone.paper.scheduler.TaskScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.logging.Level
import kotlin.reflect.KClass
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation

abstract class RedstonePlugin : JavaPlugin() {
    private val container = RedstoneContainer()
    private val main = BukkitDispatcher(this)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    final override fun onEnable() {
        check(javaClass.isAnnotationPresent(RedstoneApplication::class.java)) { "@RedstoneApplication 누락" }
        container.registerInstance(this, JavaPlugin::class)
        container.registerInstance(scope, CoroutineScope::class)
        container.registerInstance(main)

        val (properties, types) = ComponentScanner.scan(javaClass)
            .partition { it.isData && it.hasAnnotation<Configuration>() }
        registerProperties(properties)

        val components = container.load(types)
        container.start()

        components.filterIsInstance<Listener>()
            .forEach { server.pluginManager.registerEvents(it, this) }
        CommandRegistrar(this).register(components)
        TaskScheduler(scope, logger).schedule(components)
    }

    final override fun onDisable() {
        scope.cancel()
        container.close { instance, error ->
            logger.log(Level.SEVERE, "종료 실패: ${instance::class.simpleName}", error)
        }
    }

    private fun registerProperties(types: List<KClass<*>>) {
        val files = mutableMapOf<String, YamlConfiguration>()

        types.forEach { type ->
            val info = type.findAnnotation<Configuration>()!!
            val yaml = files.getOrPut(info.file) { loadYaml(info.file) }
            val section = if (info.path.isEmpty()) yaml else yaml.getConfigurationSection(info.path)
            container.registerInstance(ConfigBinder.bind(type, section?.toPlainMap().orEmpty(), info.path))
        }
    }

    private fun loadYaml(name: String): YamlConfiguration {
        val file = File(dataFolder, name)
        if (!file.exists() && getResource(name) != null) saveResource(name, false)

        return YamlConfiguration().apply { if (file.exists()) load(file) }
    }

    private fun ConfigurationSection.toPlainMap(): Map<String, Any?> =
        getValues(false).mapValues { (_, value) ->
            if (value is ConfigurationSection) value.toPlainMap() else value
        }
}