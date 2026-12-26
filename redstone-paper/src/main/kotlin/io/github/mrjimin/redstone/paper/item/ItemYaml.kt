package io.github.mrjimin.redstone.paper.item

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.inventory.ItemFlag

/** How an item looks in YAML, in items.yml and in menus. */
internal object ItemYaml {
    val KEYS = setOf(
        "material", "name", "lore", "amount", "glow", "model", "unbreakable", "max-stack", "enchants", "flags",
    )

    fun read(section: ConfigurationSection): RedstoneItem {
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
        return item
    }
}
