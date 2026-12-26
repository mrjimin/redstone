package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.paper.item.RedstoneItem
import io.github.mrjimin.redstone.paper.script.CompiledRequirement
import io.github.mrjimin.redstone.paper.script.Script
import io.github.mrjimin.redstone.paper.script.ScriptContext
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player

internal class MenuEntry(
    val name: String,
    val slots: List<Int>,
    /** The item written in the menu, or null when [reference] names a registered one. */
    val item: RedstoneItem?,
    val reference: String?,
    val show: List<CompiledRequirement>,
    val click: Script?,
    val leftClick: Script?,
    val rightClick: Script?,
)

internal class MenuDefinition(
    val id: String,
    val title: String,
    val rows: Int,
    val permission: String?,
    val command: String?,
    val open: Script?,
    val fill: RedstoneItem?,
    val entries: List<MenuEntry>,
)

/** A menu of `menus/<id>.yml`. */
internal class YamlMenu(val definition: MenuDefinition, private val menus: Menus) : Menu(definition.title, definition.rows) {
    override fun title(viewer: Player): Component = menus.title(viewer, definition.title)

    override fun draw(view: MenuView) {
        val context = ScriptContext(view.player)
        definition.entries.forEach { entry ->
            if (!entry.show.all { it.test(context) }) return@forEach
            val item = entry.item ?: menus.items[entry.reference!!] ?: return@forEach
            val values = menus.values(view.player, item)
            val clickable = entry.click != null || entry.leftClick != null || entry.rightClick != null
            val action = if (clickable) MenuAction { click -> menus.click(this, view, entry, click) } else null
            entry.slots.forEach { view.place(it, item, values, action) }
        }
        definition.fill?.let(view::fill)
    }
}
