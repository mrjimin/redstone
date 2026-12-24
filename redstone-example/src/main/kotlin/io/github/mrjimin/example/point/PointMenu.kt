package io.github.mrjimin.example.point

import io.github.mrjimin.redstone.annotation.Component
import io.github.mrjimin.redstone.paper.menu.Menu
import io.github.mrjimin.redstone.paper.menu.MenuView
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

@Component
class PointMenu(private val points: PointRepository) : Menu("&6포인트", rows = 1) {
    override fun draw(view: MenuView) {
        val uuid = view.player.uniqueId
        val amount = points[uuid]?.amount ?: return

        view.item(3, ItemStack(Material.GOLD_INGOT, amount.coerceIn(1, 64)))
        view.button(5, ItemStack(Material.EMERALD)) {
            points.update(uuid) { it.copy(amount = it.amount + 10) }
            view.redraw()
        }
    }
}
