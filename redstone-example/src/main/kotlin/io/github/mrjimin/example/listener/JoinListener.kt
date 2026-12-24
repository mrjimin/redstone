package io.github.mrjimin.example.listener

import io.github.mrjimin.example.home.HomeService
import io.github.mrjimin.redstone.annotation.Component
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

@Component
class JoinListener(private val homes: HomeService) : Listener {

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        if (!homes.welcome) return
        val player = event.player
        player.sendMessage("Hello, ${player.name}! 집 ${homes.names(player.uniqueId).size}개")
    }
}
