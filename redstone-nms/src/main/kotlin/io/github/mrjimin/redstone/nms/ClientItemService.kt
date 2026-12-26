package io.github.mrjimin.redstone.nms

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerGameModeChangeEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

/** Watches the packets of every player, so that `client_bound` items look as they are written. */
internal class ClientItemService(
    private val plugin: JavaPlugin,
    private val items: ItemRegistry,
) : Reloadable {
    // Each plugin of Redstone has its own handler in the same connection.
    private val handler = "redstone_items_${plugin.name.lowercase()}"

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
        plugin.server.onlinePlayers.forEach { player ->
            PacketInjector.remove(player, handler)
            player.updateInventory()
        }
    }

    private fun attach(player: Player) {
        PacketInjector.inject(player, handler, items) { error ->
            // One report is enough; the packet goes out unchanged.
            if (!failed) {
                failed = true
                plugin.logger.log(Level.WARNING, "Could not change a packet for client items", error)
            }
        }
        resend(player)
    }

    private fun resend(player: Player) {
        player.scheduler.runDelayed(plugin, { player.updateInventory() }, null, 1)
    }
}
