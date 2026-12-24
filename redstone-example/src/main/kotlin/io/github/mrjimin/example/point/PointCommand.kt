package io.github.mrjimin.example.point

import io.github.mrjimin.redstone.paper.annotation.Command
import io.github.mrjimin.redstone.paper.annotation.Execute
import io.github.mrjimin.redstone.paper.text.toMMComponent
import org.bukkit.entity.Player

@Command("point", "포인트")
class PointCommand(
    private val points: PointRepository,
    private val menu: PointMenu,
) {
    @Execute("menu", "메뉴")
    fun menu(player: Player) = menu.open(player)

    @Execute
    fun show(player: Player) {
        val data = points[player.uniqueId] ?: return
        player.sendMessage("&6포인트: &f${data.amount}".toMMComponent())
    }

    @Execute("add")
    fun add(player: Player) {
        points.update(player.uniqueId) { it.copy(amount = it.amount + 10) }
        show(player)
    }
}
