package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.event.RedstoneCancellable
import org.bukkit.event.inventory.ClickType

/** A click in a menu. Cancelling it keeps the menu from acting on it; items never move either way. */
class MenuClickEvent(view: MenuView, val slot: Int, val click: ClickType) : MenuEvent(view), RedstoneCancellable {
    override var isCancelled = false
}
