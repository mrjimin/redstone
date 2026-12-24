package io.github.mrjimin.example

import io.github.mrjimin.redstone.annotations.Component
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

@Component
class JoinListener(
    private val homes: HomeService
) : Listener {

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        event.player.sendMessage("Hello, ${event.player.name}! 집 ${homes.names().size}개")
    }
}