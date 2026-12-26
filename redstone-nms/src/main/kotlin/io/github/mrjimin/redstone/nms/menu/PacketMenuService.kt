package io.github.mrjimin.redstone.nms.menu

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.nms.adapter.NmsManager
import io.github.mrjimin.redstone.nms.packet.ClickMode
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.menu.PacketScreenProvider
import io.github.mrjimin.redstone.paper.menu.PacketScreens
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin

/** The open packet menus. Everything but [click], [closeByClient] and [holdsInventory] runs on server threads. */
internal class PacketMenuService(
    private val plugin: JavaPlugin,
    private val nms: NmsManager,
    private val screens: PacketScreens,
) {
    private val open = ConcurrentHashMap<UUID, PacketScreen>()
    private var lastId = 0

    @PostConstruct
    fun register() {
        val adapter = nms.adapter ?: return
        screens.provider = PacketScreenProvider { player, size, type, title, listener ->
            PacketScreen(this, adapter, player, size, WindowType.of(type, size), title, listener)
        }
    }

    // The server numbers its own windows from 1 to 100.
    @Synchronized
    fun nextContainerId(): Int {
        lastId = (lastId + 1) % 20
        return 101 + lastId
    }

    fun screen(player: Player): PacketScreen? = open[player.uniqueId]

    fun opened(screen: PacketScreen) {
        open[screen.player.uniqueId] = screen
    }

    /** Forgets the menu of [player] and gives the client its real inventory back. */
    fun ended(player: Player) {
        val screen = open.remove(player.uniqueId) ?: return
        // Nothing can be scheduled while the plugin is being disabled.
        if (plugin.isEnabled) player.scheduler.runDelayed(plugin, { player.updateInventory() }, null, 1)
        else player.updateInventory()
        screen.listener.closed()
    }

    fun shutdown(player: Player) {
        screen(player)?.close()
    }

    fun click(player: Player, containerId: Int, slot: Int, button: Int, mode: ClickMode): Boolean {
        val screen = screen(player)?.takeIf { it.containerId == containerId } ?: return false
        player.scheduler.run(plugin, {
            if (screen(player) !== screen) return@run
            screen.sendAll()
            if (mode == ClickMode.SWAP && button == ClickMode.OFFHAND_BUTTON) {
                nms.adapter?.setInventorySlot(player, OFFHAND_SLOT, player.inventory.getItem(OFFHAND_SLOT))
            }
            val click = mode.clickType(button) ?: return@run
            if (slot >= 0) screen.listener.clicked(slot, click)
        }, null)
        return true
    }

    fun closeByClient(player: Player, containerId: Int): Boolean {
        val screen = screen(player)?.takeIf { it.containerId == containerId } ?: return false
        player.scheduler.run(plugin, { if (screen(player) === screen) ended(player) }, null)
        return true
    }

    fun holdsInventory(player: Player): Boolean = screen(player)?.usesPlayerSlots == true

    // The server opened or closed a window itself, such as for a chest, a death or closeInventory().
    @Subscribe
    fun onOpen(event: InventoryOpenEvent) {
        (event.player as? Player)?.let(::ended)
    }

    @Subscribe
    fun onClose(event: InventoryCloseEvent) {
        (event.player as? Player)?.let(::ended)
    }

    @Subscribe
    fun onQuit(event: PlayerQuitEvent) = ended(event.player)

    private companion object {
        const val OFFHAND_SLOT = 40
    }
}
