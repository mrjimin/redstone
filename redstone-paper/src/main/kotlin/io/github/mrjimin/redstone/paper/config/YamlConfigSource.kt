package io.github.mrjimin.redstone.paper.config

import io.github.mrjimin.redstone.config.ConfigSource
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.plugin.java.JavaPlugin
import java.io.File

internal class YamlConfigSource(private val plugin: JavaPlugin) : ConfigSource {

    override fun load(file: String): Map<String, Any?> {
        val target = File(plugin.dataFolder, file)
        if (!target.exists() && plugin.getResource(file) != null) plugin.saveResource(file, false)

        val yaml = YamlConfiguration().apply { if (target.exists()) load(target) }
        return yaml.toPlainMap()
    }

    private fun ConfigurationSection.toPlainMap(): Map<String, Any?> =
        getValues(false).mapValues { (_, value) ->
            if (value is ConfigurationSection) value.toPlainMap() else value
        }
}
