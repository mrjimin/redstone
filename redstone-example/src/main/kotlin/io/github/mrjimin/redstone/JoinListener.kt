package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotations.Component
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

@Component
class JoinListener : Listener {
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        event.player.sendMessage("Hello, ${event.player.name}!")
    }
}