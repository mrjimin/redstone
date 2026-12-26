package io.github.mrjimin.redstone.nms.v26_3

import io.github.mrjimin.redstone.nms.adapter.NmsAdapter
import io.github.mrjimin.redstone.nms.menu.WindowType
import io.github.mrjimin.redstone.nms.packet.PacketHandler
import io.github.mrjimin.redstone.nms.v26_3.item.toNms
import io.github.mrjimin.redstone.nms.v26_3.menu.menuType
import io.github.mrjimin.redstone.nms.v26_3.packet.ChannelBridge
import io.github.mrjimin.redstone.nms.v26_3.packet.PacketRewriter
import io.github.mrjimin.redstone.nms.v26_3.player.channel
import io.github.mrjimin.redstone.nms.v26_3.player.send
import io.papermc.paper.adventure.PaperAdventure
import net.kyori.adventure.text.Component
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import net.minecraft.world.item.ItemStack as NmsStack

/** Minecraft 26.3. Loaded by name by NmsManager. */
class Adapter : NmsAdapter {
    override fun attach(player: Player, name: String, handler: PacketHandler) {
        val channel = player.channel
        channel.eventLoop().execute {
            if (channel.pipeline().get(name) != null) channel.pipeline().remove(name)
            if (channel.pipeline().get("packet_handler") != null) {
                channel.pipeline().addBefore("packet_handler", name, ChannelBridge(PacketRewriter(player, handler), handler))
            }
        }
    }

    override fun detach(player: Player, name: String) {
        val channel = player.channel
        channel.eventLoop().execute {
            if (channel.pipeline().get(name) != null) channel.pipeline().remove(name)
        }
    }

    override fun openWindow(player: Player, containerId: Int, type: WindowType, title: Component) =
        player.send(ClientboundOpenScreenPacket(containerId, type.menuType(), PaperAdventure.asVanilla(title)))

    override fun setContents(player: Player, containerId: Int, stateId: Int, items: List<ItemStack?>) =
        player.send(ClientboundContainerSetContentPacket(containerId, stateId, items.map { it.toNms() }, NmsStack.EMPTY))

    override fun setSlot(player: Player, containerId: Int, stateId: Int, slot: Int, item: ItemStack?) =
        player.send(ClientboundContainerSetSlotPacket(containerId, stateId, slot, item.toNms()))

    override fun setInventorySlot(player: Player, slot: Int, item: ItemStack?) =
        player.send(ClientboundSetPlayerInventoryPacket(slot, item.toNms()))

    override fun closeWindow(player: Player, containerId: Int) =
        player.send(ClientboundContainerClosePacket(containerId))
}
