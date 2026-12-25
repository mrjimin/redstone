package io.github.mrjimin.redstone.paper.config

import io.github.mrjimin.redstone.config.ConfigSource
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.plugin.java.JavaPlugin
import java.io.File

/**
 * Files of the plugin folder. Below application.yml lie the settings of `redstone { }` in the build,
 * so a line the server does not set keeps the value of the build.
 */
internal class YamlConfigSource(private val plugin: JavaPlugin) : ConfigSource {

    override fun load(file: String): Map<String, Any?> {
        val target = File(plugin.dataFolder, file)
        if (!target.exists()) create(file, target)

        val values = YamlConfiguration().apply { if (target.exists()) load(target) }.toPlainMap()
        if (file != "application.yml") return values
        // redstone-test.yml exists only on the classpath of tests.
        return merge(merge(jarSettings("redstone-settings.yml"), values), jarSettings("redstone-test.yml"))
    }

    /** The file of the plugin jar wins over the one the build generates. */
    private fun create(file: String, target: File) {
        if (plugin.getResource(file) != null) return plugin.saveResource(file, false)
        if (file != "application.yml") return
        plugin.getResource("redstone-application.yml")?.use { input ->
            target.parentFile.mkdirs()
            target.outputStream().use(input::copyTo)
        }
    }

    private fun jarSettings(name: String): Map<String, Any?> {
        val text = plugin.getResource(name)?.use { it.readBytes().decodeToString() }
        return text?.let { YamlConfiguration().apply { loadFromString(it) }.toPlainMap() }.orEmpty()
    }

    private fun merge(base: Map<*, *>, override: Map<*, *>): Map<String, Any?> {
        val result = base.entries.associateTo(LinkedHashMap<String, Any?>()) { it.key.toString() to it.value }
        override.forEach { (key, value) ->
            if (value == null) return@forEach
            val name = key.toString()
            val previous = result[name]
            result[name] = if (previous is Map<*, *> && value is Map<*, *>) merge(previous, value) else value
        }
        return result
    }

    private fun ConfigurationSection.toPlainMap(): Map<String, Any?> =
        getValues(false).mapValues { (_, value) ->
            if (value is ConfigurationSection) value.toPlainMap() else value
        }
}
