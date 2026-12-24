package io.github.mrjimin.redstone.paper.menu

import org.bukkit.event.inventory.ClickType

fun interface MenuAction {
    fun onClick(click: ClickType)
}
