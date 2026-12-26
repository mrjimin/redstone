package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.paper.item.RedstoneItem
import io.github.mrjimin.redstone.paper.text.toMMComponent
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder

/** A menu opened by one [player]. */
class MenuView internal constructor(
    private val support: MenuSupport,
    val player: Player,
    val menu: Menu,
    private val size: Int,
    type: InventoryType?,
    title: Component,
    private val drawer: (MenuView) -> Unit,
    private val closer: (MenuView) -> Unit,
) : InventoryHolder, MenuScreenListener {
    private val provider = support.packets.provider.takeIf { menu.packet }

    /** Whether this menu only exists for the client. */
    val isPacket: Boolean = provider != null

    private val screen: MenuScreen = provider?.create(player, size, type, title, this)
        ?: fallback(type, title)
    private var shownTitle: String? = null
    private val actions = HashMap<Int, MenuAction>()

    /** Zero based page of a [PagedMenu]. */
    var page: Int = 0

    /** Ticks since the menu opened, counted in steps of [Menu.refreshTicks]. */
    var tick: Long = 0
        internal set

    val isViewing: Boolean get() = screen.isViewing

    // Without redstone-nms, a window that only packet menus have opens as a chest with enough rows.
    private fun fallback(type: InventoryType?, title: Component): BukkitScreen =
        if (type != null && type.name in PACKET_MENU_SIZES) {
            BukkitScreen(support, this, (size + 8) / 9 * 9, size, null, title, menu.packet)
        } else {
            BukkitScreen(support, this, size, size, type, title, menu.packet)
        }

    /** A packet menu has no inventory. */
    override fun getInventory(): Inventory =
        checkNotNull(screen as? BukkitScreen) { "A packet menu has no inventory" }.inventory

    /** Shows [item] in the language of the player. */
    fun item(slot: Int, item: RedstoneItem) {
        actions.remove(slot)
        screen.set(slot, support.items.create(item, player))
    }

    internal fun place(slot: Int, item: RedstoneItem, values: Array<Pair<String, Any?>>, action: MenuAction?) {
        screen.set(slot, support.items.create(item, player, *values))
        if (action == null) actions.remove(slot) else actions[slot] = action
    }

    fun button(slot: Int, item: RedstoneItem, action: MenuAction) {
        item(slot, item)
        actions[slot] = action
    }

    /** Puts [item] into every empty slot of the menu. */
    fun fill(item: RedstoneItem) {
        val stack = support.items.create(item, player)
        for (slot in 0 until size) {
            if (screen.get(slot) == null) screen.set(slot, stack.clone())
        }
    }

    fun redraw() {
        actions.clear()
        screen.clear()
        drawer(this)
        screen.update()
    }

    internal fun retitle(text: String) {
        if (text == shownTitle) return
        shownTitle = text
        screen.title(text.toMMComponent())
    }

    internal fun show() = screen.show()

    fun close() = support.afterClick(player) { screen.close() }

    override fun clicked(slot: Int, click: ClickType) = support.click(this, slot, click)

    override fun closed() {
        if ((screen as? BukkitScreen)?.reopening == true) return
        support.closed(this)
        closer(this)
    }

    internal fun act(slot: Int, click: ClickType) {
        actions[slot]?.onClick(click)
    }
}

/** The inventory menu the player is looking at. A mock server has no top inventory while nothing is open. */
internal val Player.openMenu: MenuView?
    get() {
        val top: Inventory? = openInventory.topInventory
        return top?.holder as? MenuView
    }
