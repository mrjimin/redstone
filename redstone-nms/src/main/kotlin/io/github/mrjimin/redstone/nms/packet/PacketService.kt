package io.github.mrjimin.redstone.nms.packet

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.nms.adapter.NmsManager
import io.github.mrjimin.redstone.nms.menu.PacketMenuService
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerGameModeChangeEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

/** Watches the packets of every player, for client items and packet menus. */
internal class PacketService(
    private val plugin: JavaPlugin,
    private val nms: NmsManager,
    private val items: ItemRegistry,
    private val menus: PacketMenuService,
) : Reloadable {
    // Each plugin of Redstone has its own handler in the same connection.
    private val name = "redstone_${plugin.name.lowercase()}"

    @Volatile
    private var failed = false

    @PostConstruct
    fun start() {
        plugin.server.onlinePlayers.forEach(::attach)
    }

    @Subscribe
    fun onJoin(event: PlayerJoinEvent) = attach(event.player)

    /** The client needs other stacks in and out of creative mode. */
    @Subscribe
    fun onGameMode(event: PlayerGameModeChangeEvent) = resend(event.player)

    override fun onReload() {
        plugin.server.onlinePlayers.forEach(::resend)
    }

    @PreDestroy
    fun stop() {
        val adapter = nms.adapter ?: return
        plugin.server.onlinePlayers.forEach { player ->
            menus.shutdown(player)
            adapter.detach(player, name)
            player.updateInventory()
        }
    }

    private fun attach(player: Player) {
        val adapter = nms.adapter ?: return
        adapter.attach(player, name, handler(player))
        resend(player)
    }

    private fun handler(player: Player) = object : PacketHandler {
        override fun show(stack: ItemStack) = items.display(stack, player)

        override fun restore(stack: ItemStack) = items.restore(stack)

        override fun click(containerId: Int, slot: Int, button: Int, mode: ClickMode) =
            menus.click(player, containerId, slot, button, mode)

        override fun close(containerId: Int) = menus.closeByClient(player, containerId)

        override fun holdsInventory() = menus.holdsInventory(player)

        override fun failed(error: Throwable) {
            // One report is enough.
            if (failed) return
            failed = true
            plugin.logger.log(Level.WARNING, "Could not handle a packet of ${player.name}", error)
        }
    }

    private fun resend(player: Player) {
        player.scheduler.runDelayed(plugin, { player.updateInventory() }, null, 1)
    }
}
