package io.github.mrjimin.redstone.database.player

import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * The data of an online player is ready. Fired on the main thread, at join or shortly after
 * when the player came from a server that was still saving.
 */
class PlayerDataLoadedEvent(player: Player) : PlayerEvent(player) {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}
