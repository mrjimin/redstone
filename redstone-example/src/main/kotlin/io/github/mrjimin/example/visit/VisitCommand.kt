package io.github.mrjimin.example.visit

import io.github.mrjimin.redstone.annotation.Value
import io.github.mrjimin.redstone.paper.annotation.Command
import io.github.mrjimin.redstone.paper.annotation.Execute
import io.github.mrjimin.redstone.paper.text.toMMComponent
import org.bukkit.entity.Player

@Command("visit", "방문")
class VisitCommand(
    private val visits: VisitRepository,
    @Value("visit.message:&a방문 횟수: &e") private val message: String,
) {
    @Execute
    fun visit(player: Player) {
        val data = visits.update(player.uniqueId) { it.copy(count = it.count + 1) } ?: return
        player.sendMessage((message + data.count).toMMComponent())
    }
}
