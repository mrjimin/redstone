package io.github.mrjimin.redstone.nms.packet

import org.bukkit.inventory.ItemStack

/** Decides about the packets of one player. Runs on the network thread. */
interface PacketHandler {
    /** The stack the client sees instead of [stack], or null to leave it. */
    fun show(stack: ItemStack): ItemStack?

    /** The stored stack behind one that a creative client sends, or null. */
    fun restore(stack: ItemStack): ItemStack?

    /** True keeps the click away from the server. */
    fun click(containerId: Int, slot: Int, button: Int, mode: ClickMode): Boolean

    /** True keeps the closing of a window away from the server. */
    fun close(containerId: Int): Boolean

    /** True holds back changes of the player inventory, which would cover items of a menu. */
    fun holdsInventory(): Boolean

    /** A packet could not be handled, and goes on unchanged. */
    fun failed(error: Throwable)
}
