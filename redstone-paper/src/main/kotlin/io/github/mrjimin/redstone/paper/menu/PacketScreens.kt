package io.github.mrjimin.redstone.paper.menu

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryType

fun interface PacketScreenProvider {
    /** [type] is null for a chest of [size] slots. */
    fun create(
        player: Player,
        size: Int,
        type: InventoryType?,
        title: Component,
        listener: MenuScreenListener,
    ): MenuScreen
}

/** redstone-nms sets the [provider]. Without one, packet menus open as normal inventories. */
class PacketScreens {
    var provider: PacketScreenProvider? = null
}
