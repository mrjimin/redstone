package io.github.mrjimin.redstone.paper.item

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.inventory.ItemFlag

/** How an item looks in YAML, in items.yml and in menus. */
internal object ItemYaml {
    val KEYS = setOf(
        "material", "name", "display_name", "lore", "amount", "glow", "model", "unbreakable", "max_stack", "enchants",
        "flags", "components", "skull_owner",
    )

    /** [values] fill `%name%` in the material. The other texts are filled when the item is shown. */
    fun read(
        section: ConfigurationSection,
        values: Map<String, Any?> = emptyMap(),
        defaultMaterial: String? = null,
    ): RedstoneItem {
        val written = requireNotNull(section.getString("material") ?: defaultMaterial) { "material is missing" }
        val material = values.entries.fold(written) { text, (key, value) -> text.replace("%$key%", value.toString()) }
        val item = RedstoneItem(material)
        (section.getString("display_name") ?: section.getString("name"))?.let(item::name)
        if (section.isList("lore")) item.lore(*section.getStringList("lore").toTypedArray())
        else section.getString("lore")?.let { item.lore(it) }
        if (section.contains("amount")) item.amount(section.getInt("amount"))
        if (section.contains("glow")) item.glow(section.getBoolean("glow"))
        section.getString("model")?.let(item::model)
        item.unbreakable(section.getBoolean("unbreakable"))
        if (section.contains("max_stack")) item.maxStackSize(section.getInt("max_stack"))
        section.getConfigurationSection("enchants")?.let { enchants ->
            enchants.getKeys(false).forEach { item.enchant(it, enchants.getInt(it)) }
        }
        section.getStringList("flags").forEach { item.flags(ItemFlag.valueOf(it.uppercase())) }
        components(section.get("components"), item)
        section.getString("skull_owner")?.let(item::skullOwner)
        return item
    }

    /** A map of component names to values, or a list of lines as in `/give`. */
    private fun components(value: Any?, item: RedstoneItem) {
        when (value) {
            null -> Unit
            is List<*> -> value.forEach { item.component(it.toString()) }
            is ConfigurationSection -> value.getKeys(false).forEach {
                item.component(Snbt.component(it, value.get(it)))
            }
            else -> throw IllegalArgumentException("components must be a map or a list")
        }
    }
}
