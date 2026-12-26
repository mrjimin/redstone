package io.github.mrjimin.redstone.paper.menu

import net.kyori.adventure.text.Component
import org.bukkit.inventory.ItemStack

/** Where a menu is drawn: a Bukkit inventory, or a window that only the client knows (redstone-nms). */
interface MenuScreen {
    val isViewing: Boolean

    /** Slots after those of the menu are the inventory of the player, which only packet menus can use. */
    fun set(slot: Int, stack: ItemStack?)

    fun get(slot: Int): ItemStack?

    fun clear()

    fun title(title: Component)

    fun show()

    /** Sends what changed since the last time, when the player looks at the screen. */
    fun update()

    fun close()
}
