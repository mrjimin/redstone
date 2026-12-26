package io.github.mrjimin.redstone.nms.scoreboard

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.nms.adapter.NmsManager
import io.github.mrjimin.redstone.paper.screen.ScoreboardPackets

/** Lets sidebars and the player list draw with packets. */
internal class ScoreboardService(
    private val nms: NmsManager,
    private val packets: ScoreboardPackets,
) {
    @PostConstruct
    fun register() {
        packets.provider = nms.adapter?.scoreboard
    }
}
