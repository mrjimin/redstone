package io.github.mrjimin.example.menu

import io.github.mrjimin.redstone.paper.annotation.Command
import io.github.mrjimin.redstone.paper.annotation.Execute
import io.github.mrjimin.redstone.paper.annotation.Permission
import io.github.mrjimin.redstone.paper.annotation.Suggest
import io.github.mrjimin.redstone.paper.menu.Menus
import org.bukkit.entity.Player

/** `/menu open <id>` opens any menu of the `menus` folder, to try it out. */
@Command("menu")
@Permission("example.menu")
class MenuCommand(private val menus: Menus) {
    @Execute("open")
    fun open(player: Player, @Suggest(from = "ids") id: String) {
        if (id !in menus.ids) return player.sendMessage("$id 메뉴가 없어요")
        menus.open(player, id)
    }

    fun ids() = menus.ids.toList()
}
