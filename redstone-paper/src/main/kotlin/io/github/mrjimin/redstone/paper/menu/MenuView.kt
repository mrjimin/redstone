package io.github.mrjimin.redstone.paper.menu

import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack

/** A menu opened by one [player]. */
class MenuView internal constructor(
    private val support: MenuSupport,
    val player: Player,
    size: Int,
    title: Component,
    private val drawer: (MenuView) -> Unit,
) : InventoryHolder {
    private val items: Inventory = Bukkit.createInventory(this, size, title)
    private val actions = HashMap<Int, MenuAction>()

    /** Zero based page of a [PagedMenu]. */
    var page: Int = 0

    override fun getInventory(): Inventory = items

    fun item(slot: Int, item: ItemStack) {
        actions.remove(slot)
        items.setItem(slot, item)
    }

    fun button(slot: Int, item: ItemStack, action: MenuAction) {
        items.setItem(slot, item)
        actions[slot] = action
    }

    fun redraw() {
        actions.clear()
        items.clear()
        drawer(this)
    }

    fun close() = support.afterClick { player.closeInventory() }

    internal fun click(slot: Int, click: ClickType) {
        actions[slot]?.onClick(click)
    }
}
