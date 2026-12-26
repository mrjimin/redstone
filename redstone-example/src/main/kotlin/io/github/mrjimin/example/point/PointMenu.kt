package io.github.mrjimin.example.point

import io.github.mrjimin.redstone.annotation.Component
import io.github.mrjimin.redstone.paper.item.item
import io.github.mrjimin.redstone.paper.menu.Menu
import io.github.mrjimin.redstone.paper.menu.MenuView
import org.bukkit.Material

@Component
class PointMenu(private val points: PointRepository) : Menu("&6포인트", rows = 1) {
    override fun draw(view: MenuView) {
        val uuid = view.player.uniqueId
        val amount = points[uuid]?.amount ?: return

        view.item(3, item(Material.GOLD_INGOT) { amount(amount.coerceIn(1, 64)) })
        view.button(5, item(Material.EMERALD)) {
            points.update(uuid) { it.copy(amount = it.amount + 10) }
            view.redraw()
        }
    }
}
