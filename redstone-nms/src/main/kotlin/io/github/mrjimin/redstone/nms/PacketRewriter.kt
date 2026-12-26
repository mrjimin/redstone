package io.github.mrjimin.redstone.nms

import com.mojang.datafixers.util.Pair
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBundlePacket
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.item.ItemStack
import org.bukkit.GameMode
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.entity.Player

/** Makes new packets; the stacks of the server are never changed. */
internal class PacketRewriter(
    private val player: Player,
    private val items: ItemRegistry,
) {
    fun outgoing(packet: Any): Any = when (packet) {
        is ClientboundBundlePacket -> bundle(packet)
        is ClientboundContainerSetContentPacket -> ClientboundContainerSetContentPacket(
            packet.containerId(),
            packet.stateId(),
            packet.items().map(::show),
            show(packet.carriedItem()),
        )
        is ClientboundContainerSetSlotPacket -> ClientboundContainerSetSlotPacket(
            packet.getContainerId(),
            packet.getStateId(),
            packet.getSlot(),
            show(packet.getItem()),
        )
        is ClientboundSetCursorItemPacket -> ClientboundSetCursorItemPacket(show(packet.contents()))
        is ClientboundSetPlayerInventoryPacket ->
            ClientboundSetPlayerInventoryPacket(packet.slot(), show(packet.contents()))
        is ClientboundSetEquipmentPacket -> ClientboundSetEquipmentPacket(
            packet.getEntity(),
            packet.getSlots().map { Pair.of(it.first, show(it.second)) },
            true,
        )
        // Dropped items and item frames.
        is ClientboundSetEntityDataPacket ->
            ClientboundSetEntityDataPacket(packet.id(), packet.packedItems().map(::show))
        else -> packet
    }

    fun incoming(packet: Any): Any {
        if (packet !is ServerboundSetCreativeModeSlotPacket || player.gameMode != GameMode.CREATIVE) return packet
        val original = items.restore(CraftItemStack.asBukkitCopy(packet.itemStack())) ?: return packet
        return ServerboundSetCreativeModeSlotPacket(packet.slotNum(), CraftItemStack.asNMSCopy(original))
    }

    @Suppress("UNCHECKED_CAST")
    private fun bundle(packet: ClientboundBundlePacket): ClientboundBundlePacket =
        ClientboundBundlePacket(
            packet.subPackets().map { outgoing(it) as Packet<in ClientGamePacketListener> },
        )

    @Suppress("UNCHECKED_CAST")
    private fun show(data: SynchedEntityData.DataValue<*>): SynchedEntityData.DataValue<*> {
        val stack = data.value() as? ItemStack ?: return data
        return SynchedEntityData.DataValue(data.id(), data.serializer() as EntityDataSerializer<ItemStack>, show(stack))
    }

    private fun show(stack: ItemStack): ItemStack {
        // Items of Redstone always have components of their own.
        if (stack.isEmpty || stack.componentsPatch.isEmpty) return stack
        val shown = items.display(CraftItemStack.asBukkitCopy(stack), player) ?: return stack
        return CraftItemStack.asNMSCopy(shown)
    }
}
