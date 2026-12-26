package io.github.mrjimin.redstone.nms.v26_3

import io.github.mrjimin.redstone.nms.NmsAdapter
import io.github.mrjimin.redstone.nms.PacketHandler
import io.github.mrjimin.redstone.nms.WindowType
import io.netty.channel.Channel
import io.papermc.paper.adventure.PaperAdventure
import net.kyori.adventure.text.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket
import net.minecraft.world.inventory.MenuType
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import net.minecraft.world.item.ItemStack as NmsStack

/** Minecraft 26.3. Loaded by name by NmsManager. */
class Adapter : NmsAdapter {
    override fun attach(player: Player, name: String, handler: PacketHandler) {
        val channel = channel(player)
        channel.eventLoop().execute {
            if (channel.pipeline().get(name) != null) channel.pipeline().remove(name)
            if (channel.pipeline().get("packet_handler") != null) {
                channel.pipeline().addBefore("packet_handler", name, ChannelBridge(PacketRewriter(player, handler), handler))
            }
        }
    }

    override fun detach(player: Player, name: String) {
        val channel = channel(player)
        channel.eventLoop().execute {
            if (channel.pipeline().get(name) != null) channel.pipeline().remove(name)
        }
    }

    override fun openWindow(player: Player, containerId: Int, type: WindowType, title: Component) =
        send(player, ClientboundOpenScreenPacket(containerId, menuType(type), PaperAdventure.asVanilla(title)))

    override fun setContents(player: Player, containerId: Int, stateId: Int, items: List<ItemStack?>) =
        send(player, ClientboundContainerSetContentPacket(containerId, stateId, items.map(::nms), NmsStack.EMPTY))

    override fun setSlot(player: Player, containerId: Int, stateId: Int, slot: Int, item: ItemStack?) =
        send(player, ClientboundContainerSetSlotPacket(containerId, stateId, slot, nms(item)))

    override fun setInventorySlot(player: Player, slot: Int, item: ItemStack?) =
        send(player, ClientboundSetPlayerInventoryPacket(slot, nms(item)))

    override fun closeWindow(player: Player, containerId: Int) =
        send(player, ClientboundContainerClosePacket(containerId))

    private fun nms(item: ItemStack?): NmsStack = if (item == null) NmsStack.EMPTY else CraftItemStack.asNMSCopy(item)

    private fun send(player: Player, packet: Packet<*>) {
        (player as CraftPlayer).handle.connection.connection.send(packet)
    }

    private fun channel(player: Player): Channel = (player as CraftPlayer).handle.connection.connection.channel

    private fun menuType(type: WindowType): MenuType<*> = when (type) {
        WindowType.GENERIC_9X1 -> MenuType.GENERIC_9x1
        WindowType.GENERIC_9X2 -> MenuType.GENERIC_9x2
        WindowType.GENERIC_9X3 -> MenuType.GENERIC_9x3
        WindowType.GENERIC_9X4 -> MenuType.GENERIC_9x4
        WindowType.GENERIC_9X5 -> MenuType.GENERIC_9x5
        WindowType.GENERIC_9X6 -> MenuType.GENERIC_9x6
        WindowType.GENERIC_3X3 -> MenuType.GENERIC_3x3
        WindowType.HOPPER -> MenuType.HOPPER
        WindowType.FURNACE -> MenuType.FURNACE
        WindowType.BREWING_STAND -> MenuType.BREWING_STAND
        WindowType.SHULKER_BOX -> MenuType.SHULKER_BOX
    }
}
