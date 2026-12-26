package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.paper.text.toMMComponent
import org.bukkit.entity.Player

/**
 * A chest menu whose items cannot be taken. Register a subclass as a component and call [open].
 *
 * @param title MiniMessage or legacy color codes.
 */
abstract class Menu(private val title: String, private val rows: Int = 3) {
    internal lateinit var support: MenuSupport

    init {
        require(rows in 1..6) { "rows must be between 1 and 6" }
    }

    /** Places the items. Runs on every [open] and [MenuView.redraw]. */
    protected abstract fun draw(view: MenuView)

    /** Runs when the player closes this menu, also by opening another one. */
    protected open fun onClose(view: MenuView) {}

    fun open(player: Player) = support.afterClick(player) {
        val view = MenuView(support, player, rows * 9, title.toMMComponent(), ::draw, ::onClose)
        view.redraw()
        player.openInventory(view.getInventory())
    }
}
