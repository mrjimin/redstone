package io.github.mrjimin.example.point

import io.github.mrjimin.redstone.paper.annotation.CommandController
import io.github.mrjimin.redstone.paper.annotation.CommandMapping
import io.github.mrjimin.redstone.paper.text.toMMComponent
import org.bukkit.entity.Player

@CommandController("point", "포인트")
class PointCommand(private val points: PointRepository) {
    @CommandMapping
    fun show(player: Player) {
        val data = points[player.uniqueId] ?: return
        player.sendMessage("&6포인트: &f${data.amount}".toMMComponent())
    }

    @CommandMapping("add")
    fun add(player: Player) {
        points.update(player.uniqueId) { it.copy(amount = it.amount + 10) }
        show(player)
    }
}
