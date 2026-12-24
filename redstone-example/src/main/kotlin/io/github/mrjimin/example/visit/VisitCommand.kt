package io.github.mrjimin.example.visit

import io.github.mrjimin.redstone.paper.annotation.CommandController
import io.github.mrjimin.redstone.paper.annotation.CommandMapping
import io.github.mrjimin.redstone.paper.text.toMMComponent
import org.bukkit.entity.Player

@CommandController("visit", "방문")
class VisitCommand(private val visits: VisitRepository) {
    @CommandMapping
    fun visit(player: Player) {
        val data = visits.update(player.uniqueId) { it.copy(count = it.count + 1) } ?: return
        player.sendMessage("&a방문 횟수: &e${data.count}".toMMComponent())
    }
}
