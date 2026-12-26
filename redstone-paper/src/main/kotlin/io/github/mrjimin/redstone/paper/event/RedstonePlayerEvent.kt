package io.github.mrjimin.redstone.paper.event

import org.bukkit.entity.Player

/** A Redstone event about one player. Suspending listeners continue on the thread of the player. */
interface RedstonePlayerEvent {
    val player: Player
}
