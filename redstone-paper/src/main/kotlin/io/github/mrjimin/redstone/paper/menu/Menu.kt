package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.paper.text.toMMComponent
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryType

/**
 * A chest menu whose items cannot be taken. Register a subclass as a component and call [open].
 *
 * @param title MiniMessage or legacy color codes.
 */
abstract class Menu(private val title: String, private val rows: Int = 3) {
    internal lateinit var support: MenuSupport

    /** Null for a chest. */
    internal open val inventoryType: InventoryType? get() = null
    internal open val size: Int get() = rows * 9

    /** A name for listeners of menu events; the file name of a YAML menu. */
    open val id: String? get() = null

    /** Opens without a server inventory, with redstone-nms. The inventory of the player can be drawn on too. */
    open val packet: Boolean get() = false

    /** Redraws the menu this often while it is open. 0 never does. */
    open val refreshTicks: Long get() = 0

    init {
        require(rows in 1..6) { "rows must be between 1 and 6" }
    }

    /** Places the items. Runs on every [open] and [MenuView.redraw]. */
    protected abstract fun draw(view: MenuView)

    /** Runs when the player closes this menu, also by opening another one. */
    protected open fun onClose(view: MenuView) {}

    /** The title that [viewer] sees. */
    protected open fun title(viewer: Player): Component = title.toMMComponent()

    fun open(player: Player) = support.afterClick(player) {
        val view = MenuView(support, player, this, size, inventoryType, title(player), ::draw, ::onClose)
        support.open(view)
    }
}
