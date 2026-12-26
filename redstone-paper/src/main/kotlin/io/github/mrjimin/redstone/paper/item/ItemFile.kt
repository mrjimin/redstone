package io.github.mrjimin.redstone.paper.item

import io.github.mrjimin.redstone.paper.message.Messages
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.inventory.ItemFlag
import org.bukkit.plugin.java.JavaPlugin
import java.io.File

/** Reads items.yml. A wrong item is left out with a warning; a file that is not YAML throws. */
internal class ItemFile(
    private val plugin: JavaPlugin,
    private val messages: Messages,
    private val actions: Map<String, RedstoneItemAction>,
) {
    fun read(file: File): Map<String, RedstoneItem> {
        val yaml = YamlConfiguration().apply { load(file) }
        return yaml.getKeys(false).mapNotNull { id ->
            runCatching {
                id to item(requireNotNull(yaml.getConfigurationSection(id)) { "not a section" })
            }.onFailure { plugin.logger.warning("items.yml: $id: ${it.message}") }.getOrNull()
        }.toMap()
    }

    private fun item(section: ConfigurationSection): RedstoneItem {
        val unknown = section.getKeys(false) - KEYS - TRIGGERS.keys
        require(unknown.isEmpty()) { "unknown keys: ${unknown.joinToString()}" }

        val item = RedstoneItem(requireNotNull(section.getString("material")) { "material is missing" })
        section.getString("name")?.let(item::name)
        if (section.isList("lore")) item.lore(*section.getStringList("lore").toTypedArray())
        else section.getString("lore")?.let { item.lore(it) }
        if (section.contains("amount")) item.amount(section.getInt("amount"))
        if (section.contains("glow")) item.glow(section.getBoolean("glow"))
        section.getString("model")?.let(item::model)
        item.unbreakable(section.getBoolean("unbreakable"))
        if (section.contains("max-stack")) item.maxStackSize(section.getInt("max-stack"))
        section.getConfigurationSection("enchants")?.let { enchants ->
            enchants.getKeys(false).forEach { item.enchant(it, enchants.getInt(it)) }
        }
        section.getStringList("flags").forEach { item.flags(ItemFlag.valueOf(it.uppercase())) }

        val cooldown = section.getInt("cooldown")
        TRIGGERS.forEach { (key, trigger) ->
            val steps = section.getStringList(key).map(::step)
            if (steps.isNotEmpty()) {
                item.on(trigger, cooldown = cooldown) { use -> steps.forEach { it(use) } }
            }
        }
        return item
    }

    /** `name: argument`, or only `cancel`. */
    private fun step(line: String): (ItemUse) -> Unit {
        val name = line.substringBefore(':').trim()
        val argument = line.substringAfter(':', "").trim()
        if (name == "cancel") return { it.cancel() }
        require(argument.isNotEmpty()) { "'$line' needs a value" }
        return when (name) {
            "message" -> { use ->
                messages.text(use.player, argument, mapOf("player" to use.player.name)).forEach(use.player::sendMessage)
            }
            "command" -> { use -> use.player.performCommand(argument.replace("{player}", use.player.name)) }
            "console" -> { use ->
                val server = plugin.server
                server.dispatchCommand(server.consoleSender, argument.replace("{player}", use.player.name))
            }
            "sound" -> { use -> use.player.playSound(use.player.location, argument, 1f, 1f) }
            else -> {
                val action = requireNotNull(actions[name]) { "unknown action: $name" }
                return { use -> action.run(use, argument) }
            }
        }
    }

    companion object {
        val BUILT_IN = setOf("cancel", "message", "command", "console", "sound")
        private val KEYS = setOf(
            "material", "name", "lore", "amount", "glow", "model", "unbreakable", "max-stack", "enchants", "flags",
            "cooldown",
        )
        private val TRIGGERS = ItemTrigger.entries.associateBy { "on-" + it.name.lowercase().replace('_', '-') }
    }
}
