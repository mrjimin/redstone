package io.github.mrjimin.redstone.paper.item

import io.github.mrjimin.redstone.paper.script.ScriptContext
import io.github.mrjimin.redstone.paper.script.Scripts
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.plugin.java.JavaPlugin
import java.io.File

/** Reads items.yml. A wrong item is left out with a warning; a file that is not YAML throws. */
internal class ItemFile(
    private val plugin: JavaPlugin,
    private val scripts: Scripts,
) {
    fun read(file: File): Map<String, RedstoneItem> {
        val yaml = YamlConfiguration().apply { load(file) }
        return yaml.getKeys(false).mapNotNull { id ->
            runCatching {
                id to item(requireNotNull(yaml.getConfigurationSection(id)) { "not a section" })
            }.onFailure { plugin.logger.warning("${file.name}: $id: ${it.message}") }.getOrNull()
        }.toMap()
    }

    private fun item(section: ConfigurationSection): RedstoneItem {
        val unknown = section.getKeys(false) - ItemYaml.KEYS - SCRIPT_KEYS - CLIENT_BOUND
        require(unknown.isEmpty()) { "unknown keys: ${unknown.joinToString()}" }

        val item = ItemYaml.read(section)
        item.clientBound = clientBound(section)
        TRIGGERS.forEach { (key, trigger) ->
            val script = scripts.script(
                section.get("${key}_commands"),
                section.get("${key}_requirement"),
                section.get("cooldown"),
            ) ?: return@forEach
            item.on(trigger) { use ->
                scripts.run(script, "item:${use.item.id}:${use.trigger}", ScriptContext(use.player, use))
            }
        }
        return item
    }

    private fun clientBound(section: ConfigurationSection): RedstoneItem? {
        if (!section.contains(CLIENT_BOUND)) return null
        val client = requireNotNull(section.getConfigurationSection(CLIENT_BOUND)) { "$CLIENT_BOUND is not a section" }
        // The amount is always that of the stored item.
        val unknown = client.getKeys(false) - (ItemYaml.KEYS - "amount")
        require(unknown.isEmpty()) { "unknown keys in $CLIENT_BOUND: ${unknown.joinToString()}" }
        return ItemYaml.read(client, defaultMaterial = section.getString("material"))
    }

    private companion object {
        const val CLIENT_BOUND = "client_bound"
        val TRIGGERS = ItemTrigger.entries.associateBy { it.name.lowercase() }
        val SCRIPT_KEYS = TRIGGERS.keys.flatMap { listOf("${it}_commands", "${it}_requirement") }.toSet() + "cooldown"
    }
}
