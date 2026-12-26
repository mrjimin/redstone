package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.event.RedstoneEvent
import io.github.mrjimin.redstone.paper.event.RedstonePlayerEvent
import org.bukkit.entity.Player

/** An event of a menu, of both inventory and packet menus. */
abstract class MenuEvent(val view: MenuView) : RedstoneEvent(), RedstonePlayerEvent {
    override val player: Player get() = view.player

    val menu: Menu get() = view.menu
}
