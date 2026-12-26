package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.event.RedstoneCancellable

/** A menu is about to open. */
class MenuOpenEvent(view: MenuView) : MenuEvent(view), RedstoneCancellable {
    override var isCancelled = false
}
