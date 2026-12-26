package io.github.mrjimin.example.stats

import io.github.mrjimin.redstone.paper.annotation.Listener
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.stats.Stats
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BlockBreakEvent

@Listener
class MiningListener(private val stats: Stats) {

    @Subscribe(priority = EventPriority.MONITOR)
    fun onBreak(event: BlockBreakEvent) {
        if (!event.isCancelled) stats.add(event.player, "mined")
    }
}
