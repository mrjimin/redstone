package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.paper.text.toMMComponent
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.ItemStack

/** A [Menu] that shows [items] page by page. The last row holds the page buttons. */
abstract class PagedMenu<T>(title: String, private val rows: Int = 6) : Menu(title, rows) {
    init {
        require(rows >= 2) { "rows must be at least 2" }
    }

    protected abstract fun items(viewer: Player): List<T>

    protected abstract fun icon(item: T): ItemStack

    protected open fun onSelect(view: MenuView, item: T, click: ClickType) {}

    protected open fun previousIcon(): ItemStack = arrow("&ePrevious")

    protected open fun nextIcon(): ItemStack = arrow("&eNext")

    final override fun draw(view: MenuView) {
        val all = items(view.player)
        val size = (rows - 1) * 9
        val last = ((all.size - 1) / size).coerceAtLeast(0)
        view.page = view.page.coerceIn(0, last)

        all.drop(view.page * size).take(size).forEachIndexed { slot, item ->
            view.button(slot, icon(item)) { click -> onSelect(view, item, click) }
        }
        if (view.page > 0) view.button(size, previousIcon()) { turn(view, -1) }
        if (view.page < last) view.button(size + 8, nextIcon()) { turn(view, 1) }
    }

    private fun turn(view: MenuView, step: Int) {
        view.page += step
        view.redraw()
    }

    private fun arrow(name: String) =
        ItemStack(Material.ARROW).apply { editMeta { it.displayName(name.toMMComponent()) } }
}
