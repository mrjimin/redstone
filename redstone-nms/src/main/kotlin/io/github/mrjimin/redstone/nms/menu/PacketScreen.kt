package io.github.mrjimin.redstone.nms.menu

import io.github.mrjimin.redstone.nms.adapter.NmsAdapter
import io.github.mrjimin.redstone.paper.menu.MenuScreen
import io.github.mrjimin.redstone.paper.menu.MenuScreenListener
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** A window only the client knows. The server never has an inventory for it, so nothing can be taken. */
internal class PacketScreen(
    private val service: PacketMenuService,
    private val adapter: NmsAdapter,
    val player: Player,
    private val size: Int,
    private val type: WindowType,
    private var title: Component,
    val listener: MenuScreenListener,
) : MenuScreen {
    private val items = arrayOfNulls<ItemStack>(size + PLAYER_SLOTS)
    private var sent = emptyList<ItemStack?>()
    private var titleChanged = false
    private var stateId = 0

    /** Read by the network thread. */
    @Volatile
    var containerId = 0
        private set

    @Volatile
    var usesPlayerSlots = false
        private set

    override val isViewing: Boolean get() = service.screen(player) === this

    override fun set(slot: Int, stack: ItemStack?) {
        items[slot] = stack
    }

    override fun get(slot: Int): ItemStack? = items[slot]

    override fun clear() = items.fill(null)

    override fun title(title: Component) {
        this.title = title
        titleChanged = true
    }

    override fun show() {
        // Ends whatever is open, so that the server has no other window of its own.
        player.closeInventory()
        containerId = service.nextContainerId()
        usesPlayerSlots = items.drop(size).any { it != null }
        service.opened(this)
        adapter.openWindow(player, containerId, type, title)
        titleChanged = false
        sendAll()
    }

    override fun update() {
        if (!isViewing) return
        usesPlayerSlots = items.drop(size).any { it != null }
        if (titleChanged) {
            titleChanged = false
            adapter.openWindow(player, containerId, type, title)
            sendAll()
            return
        }
        val now = contents()
        now.forEachIndexed { slot, stack ->
            if (stack != sent.getOrNull(slot)) adapter.setSlot(player, containerId, ++stateId, slot, stack)
        }
        sent = now
    }

    override fun close() {
        if (!isViewing) return
        adapter.closeWindow(player, containerId)
        service.ended(player)
    }

    /** Also undoes what the client did on its own after a click. */
    fun sendAll() {
        val now = contents()
        adapter.setContents(player, containerId, ++stateId, now)
        sent = now
    }

    /** Slots of the player that the menu leaves empty show what the player has. */
    private fun contents(): List<ItemStack?> = List(items.size) { slot ->
        items[slot]?.clone() ?: if (slot < size) null else real(slot - size)
    }

    // A window has the main inventory first and the hotbar last.
    private fun real(index: Int): ItemStack? =
        player.inventory.getItem(if (index < 27) index + 9 else index - 27)?.clone()

    companion object {
        const val PLAYER_SLOTS = 36
    }
}
