package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.paper.item.RedstoneItem
import io.github.mrjimin.redstone.paper.text.toMMComponent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder

/** A menu opened by one [player]. */
class MenuView internal constructor(
    private val support: MenuSupport,
    val player: Player,
    private val size: Int,
    private val type: InventoryType?,
    title: Component,
    private val drawer: (MenuView) -> Unit,
    private val closer: (MenuView) -> Unit,
) : InventoryHolder {
    private var items: Inventory = create(title)
    private var shownTitle: String? = null
    private var reopening = false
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
        val viewing = player.openMenu === this
        val before = items
        actions.clear()
        items.clear()
        drawer(this)
        if (viewing && items !== before) reopen()
    }

    /** The title of an inventory cannot change, so a new one takes its place. Call before placing items. */
    internal fun retitle(text: String) {
        if (text == shownTitle) return
        shownTitle = text
        items = create(text.toMMComponent())
    }

    private fun create(title: Component): Inventory =
        if (type == null) Bukkit.createInventory(this, size, title) else Bukkit.createInventory(this, type, title)

    private fun reopen() = support.afterClick(player) {
        if (player.openMenu !== this) return@afterClick
        // Opening closes the old inventory, which is not the player closing the menu.
        reopening = true
        try {
            player.openInventory(items)
        } finally {
            reopening = false
        }
    }

    fun close() = support.afterClick(player) { player.closeInventory() }

    internal fun closed() {
        if (!reopening) closer(this)
    }

    internal fun click(slot: Int, click: ClickType) {
        actions[slot]?.onClick(click)
    }
}

/** The menu the player is looking at. A mock server has no top inventory while nothing is open. */
internal val Player.openMenu: MenuView?
    get() {
        val top: Inventory? = openInventory.topInventory
        return top?.holder as? MenuView
    }
