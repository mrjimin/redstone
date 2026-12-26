package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.paper.item.RedstoneItem
import io.github.mrjimin.redstone.paper.script.CompiledRequirement
import io.github.mrjimin.redstone.paper.script.Script
import io.github.mrjimin.redstone.paper.script.ScriptContext
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.event.inventory.InventoryType

internal enum class EntryType { ITEM, PAGE, NEXT_PAGE, PREVIOUS_PAGE }

internal class MenuEntry(
    val name: String,
    val type: EntryType,
    val slots: List<Int>,
    /** Of the items in one slot, the one with the lowest number is shown. */
    val priority: Int,
    /** The item written in the menu, or null when it is [reference] or made for each entry of a page. */
    val item: RedstoneItem?,
    val reference: String?,
    val section: ConfigurationSection,
    val source: PageSource?,
    val view: List<CompiledRequirement>,
    /** Items shown one after another, each for [interval] ticks. Empty for a still item. */
    val frames: List<RedstoneItem>,
    val interval: Int,
    /** By `click`, `left_click`, `right_click`, `shift_left_click` and `shift_right_click`. */
    val scripts: Map<String, Script>,
)

internal class MenuDefinition(
    val id: String,
    /** Shown one after another when there are more than one. */
    val titles: List<String>,
    val titleInterval: Int,
    val updateInterval: Int,
    val packet: Boolean,
    val type: MenuType,
    val commands: List<String>,
    /** `open_requirement` and `open_commands`. */
    val open: Script?,
    val fill: RedstoneItem?,
    val entries: List<MenuEntry>,
)

/** A menu of `menus/<id>.yml`. */
internal class YamlMenu(val definition: MenuDefinition, private val menus: Menus) :
    Menu(definition.titles.first(), (definition.type.size / 9).coerceIn(1, 6)) {

    override val inventoryType: InventoryType? get() = definition.type.type
    override val size: Int get() = definition.type.size
    override val id: String get() = definition.id
    override val packet: Boolean get() = definition.packet

    override val refreshTicks: Long = listOfNotNull(
        definition.updateInterval,
        definition.titleInterval.takeIf { definition.titles.size > 1 },
    ).plus(definition.entries.filter { it.frames.isNotEmpty() }.map { it.interval })
        .filter { it > 0 }
        .fold(0) { a, b -> gcd(a, b) }
        .toLong()

    override fun draw(view: MenuView) {
        val context = ScriptContext(view.player)
        // The last one placed stays, so the lowest priority number comes last.
        val visible = definition.entries
            .filter { entry -> entry.view.all { it.test(context) } }
            .sortedByDescending { it.priority }
        val lists = visible.filter { it.type == EntryType.PAGE }.associateWith { menus.entries(view.player, it.source!!) }
        val pages = lists.maxOfOrNull { (entry, list) -> (list.size + entry.slots.size - 1) / entry.slots.size }
            ?.coerceAtLeast(1) ?: 1
        view.page = view.page.coerceIn(0, pages - 1)
        val numbers = mapOf("current_page" to (view.page + 1).toString(), "max_page" to pages.toString())
        val title = definition.titles[frame(view, definition.titleInterval, definition.titles.size)]
        view.retitle(menus.title(view.player, title, numbers))

        visible.forEach { entry ->
            when (entry.type) {
                EntryType.ITEM -> place(view, entry, entry.slots, numbers)
                EntryType.PREVIOUS_PAGE -> if (view.page > 0) place(view, entry, entry.slots, numbers, -1)
                EntryType.NEXT_PAGE -> if (view.page < pages - 1) place(view, entry, entry.slots, numbers, 1)
                EntryType.PAGE -> lists.getValue(entry)
                    .drop(view.page * entry.slots.size)
                    .zip(entry.slots)
                    .forEach { (values, slot) -> place(view, entry, listOf(slot), values + numbers) }
            }
        }
        definition.fill?.let(view::fill)
    }

    private fun frame(view: MenuView, interval: Int, count: Int): Int =
        if (count <= 1 || interval <= 0) 0 else ((view.tick / interval) % count).toInt()

    private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

    private fun place(view: MenuView, entry: MenuEntry, slots: List<Int>, values: Map<String, String>, turn: Int = 0) {
        val item = entry.frames.getOrNull(frame(view, entry.interval, entry.frames.size))
            ?: menus.icon(entry, values)
            ?: return
        val action = if (entry.scripts.isEmpty() && turn == 0) {
            null
        } else {
            MenuAction { click ->
                menus.click(this, view, entry, click, values)
                if (turn != 0) {
                    view.page += turn
                    view.redraw()
                }
            }
        }
        val filled: Array<Pair<String, Any?>> = values.map { it.key to it.value }.toTypedArray()
        slots.forEach { view.place(it, item, filled, action) }
    }
}
