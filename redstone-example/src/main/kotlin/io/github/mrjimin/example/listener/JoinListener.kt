package io.github.mrjimin.example.listener

import io.github.mrjimin.example.home.HomeService
import io.github.mrjimin.redstone.paper.annotation.Listener
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import org.bukkit.event.player.PlayerJoinEvent

@Listener
class JoinListener(private val homes: HomeService) {

    @Subscribe
    fun onJoin(event: PlayerJoinEvent) {
        if (!homes.welcome) return
        val player = event.player
        player.sendMessage("Hello, ${player.name}! 집 ${homes.names(player.uniqueId).size}개")
    }
}
