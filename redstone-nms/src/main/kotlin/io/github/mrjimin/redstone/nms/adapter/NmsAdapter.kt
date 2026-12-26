package io.github.mrjimin.redstone.nms.adapter

import io.github.mrjimin.redstone.nms.menu.WindowType
import io.github.mrjimin.redstone.nms.packet.PacketHandler
import io.github.mrjimin.redstone.paper.screen.ScoreboardPacketProvider
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/**
 * Everything that depends on the server version. Each version module has a class `Adapter` in the package
 * `io.github.mrjimin.redstone.nms.<version>`, such as `v26_3`.
 */
interface NmsAdapter {
    /** The scoreboard packets of sidebars and the player list. */
    val scoreboard: ScoreboardPacketProvider

    /** Sends the packets of [player] through [handler]. [name] is unique to the plugin. */
    fun attach(player: Player, name: String, handler: PacketHandler)

    fun detach(player: Player, name: String)

    /** Sending the same [containerId] again changes the title without closing the window. */
    fun openWindow(player: Player, containerId: Int, type: WindowType, title: Component)

    /** All slots of the window, those of the player inventory included. Also empties the cursor. */
    fun setContents(player: Player, containerId: Int, stateId: Int, items: List<ItemStack?>)

    fun setSlot(player: Player, containerId: Int, stateId: Int, slot: Int, item: ItemStack?)

    /** A slot of the player inventory, as Bukkit numbers them. */
    fun setInventorySlot(player: Player, slot: Int, item: ItemStack?)

    fun closeWindow(player: Player, containerId: Int)
}
