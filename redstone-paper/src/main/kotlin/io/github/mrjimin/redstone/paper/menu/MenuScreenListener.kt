package io.github.mrjimin.redstone.paper.menu

import org.bukkit.event.inventory.ClickType

/** What a [MenuScreen] reports, on the thread of the player. */
interface MenuScreenListener {
    fun clicked(slot: Int, click: ClickType)

    fun closed()
}
