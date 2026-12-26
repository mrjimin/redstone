package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.paper.item.RedstoneItem
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder

/** A menu opened by one [player]. */
class MenuView internal constructor(
    private val support: MenuSupport,
    val player: Player,
    size: Int,
    title: Component,
    private val drawer: (MenuView) -> Unit,
    private val closer: (MenuView) -> Unit,
) : InventoryHolder {
    private val items: Inventory = Bukkit.createInventory(this, size, title)
    private val actions = HashMap<Int, MenuAction>()

    /** Zero based page of a [PagedMenu]. */
    var page: Int = 0

    override fun getInventory(): Inventory = items

    /** Shows [item] in the language of the player. */
    fun item(slot: Int, item: RedstoneItem) {
        actions.remove(slot)
        items.setItem(slot, support.items.create(item, player))
    }

    internal fun place(slot: Int, item: RedstoneItem, values: Array<Pair<String, Any?>>, action: MenuAction?) {
        items.setItem(slot, support.items.create(item, player, *values))
        if (action == null) actions.remove(slot) else actions[slot] = action
    }

    fun button(slot: Int, item: RedstoneItem, action: MenuAction) {
        item(slot, item)
        actions[slot] = action
    }

    /** Puts [item] into every empty slot. */
    fun fill(item: RedstoneItem) {
        val stack = support.items.create(item, player)
        for (slot in 0 until items.size) {
            if (items.getItem(slot) == null) items.setItem(slot, stack.clone())
        }
    }

    fun redraw() {
        actions.clear()
        items.clear()
        drawer(this)
    }

    fun close() = support.afterClick(player) { player.closeInventory() }

    internal fun closed() = closer(this)

    internal fun click(slot: Int, click: ClickType) {
        actions[slot]?.onClick(click)
    }
}
