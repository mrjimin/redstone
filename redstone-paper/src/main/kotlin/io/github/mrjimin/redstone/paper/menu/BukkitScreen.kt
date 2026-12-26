package io.github.mrjimin.redstone.paper.menu

import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

internal class BukkitScreen(
    private val support: MenuSupport,
    private val view: MenuView,
    private val size: Int,
    /** The slots of the menu; a chest that stands in for another window has more. */
    private val menuSize: Int,
    private val type: InventoryType?,
    title: Component,
    /** True for a packet menu without redstone-nms: its slots outside the inventory are left out. */
    private val lenient: Boolean,
) : MenuScreen {
    var inventory: Inventory = create(title)
        private set
    private var replaced = false

    /** Opening closes the old inventory, which is not the player closing the menu. */
    var reopening = false
        private set

    override val isViewing: Boolean get() = view.player.openMenu === view

    override fun set(slot: Int, stack: ItemStack?) {
        if (lenient && slot >= menuSize) return
        inventory.setItem(slot, stack)
    }

    override fun get(slot: Int): ItemStack? = inventory.getItem(slot)

    override fun clear() = inventory.clear()

    /** The title of an inventory cannot change, so a new one takes its place. */
    override fun title(title: Component) {
        val old = inventory
        inventory = create(title)
        inventory.contents = old.contents
        replaced = true
    }

    override fun show() {
        replaced = false
        view.player.openInventory(inventory)
    }

    override fun update() {
        if (!replaced || !isViewing) return
        support.afterClick(view.player) {
            if (!isViewing) return@afterClick
            reopening = true
            try {
                show()
            } finally {
                reopening = false
            }
        }
    }

    override fun close() {
        view.player.closeInventory()
    }

    private fun create(title: Component): Inventory =
        if (type == null) Bukkit.createInventory(view, size, title) else Bukkit.createInventory(view, type, title)
}
