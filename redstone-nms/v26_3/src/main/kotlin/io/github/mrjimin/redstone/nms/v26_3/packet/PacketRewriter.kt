package io.github.mrjimin.redstone.nms.v26_3.packet

import com.mojang.datafixers.util.Pair
import io.github.mrjimin.redstone.nms.packet.ClickMode
import io.github.mrjimin.redstone.nms.packet.PacketHandler
import io.github.mrjimin.redstone.nms.v26_3.item.toBukkit
import io.github.mrjimin.redstone.nms.v26_3.item.toNms
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBundlePacket
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.item.ItemStack
import org.bukkit.GameMode
import org.bukkit.entity.Player

/** Makes new packets; the stacks of the server are never changed. */
internal class PacketRewriter(
    private val player: Player,
    private val handler: PacketHandler,
) {
    fun outgoing(packet: Any): Any? = when (packet) {
        is ClientboundBundlePacket -> bundle(packet)
        is ClientboundContainerSetContentPacket ->
            // Window 0 is the inventory of the player.
            if (packet.containerId() == 0 && handler.holdsInventory()) null
            else ClientboundContainerSetContentPacket(
                packet.containerId(),
                packet.stateId(),
                packet.items().map(::show),
                show(packet.carriedItem()),
            )
        is ClientboundContainerSetSlotPacket ->
            if (packet.getContainerId() == 0 && handler.holdsInventory()) null
            else ClientboundContainerSetSlotPacket(
                packet.getContainerId(),
                packet.getStateId(),
                packet.getSlot(),
                show(packet.getItem()),
            )
        is ClientboundSetPlayerInventoryPacket ->
            if (packet.slot() < 36 && handler.holdsInventory()) null
            else ClientboundSetPlayerInventoryPacket(packet.slot(), show(packet.contents()))
        is ClientboundSetCursorItemPacket -> ClientboundSetCursorItemPacket(show(packet.contents()))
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

    fun incoming(packet: Any): Any? = when (packet) {
        is ServerboundContainerClickPacket -> {
            val consumed = handler.click(
                packet.containerId(),
                packet.slotNum().toInt(),
                packet.buttonNum().toInt(),
                mode(packet.containerInput()),
            )
            if (consumed) null else packet
        }
        is ServerboundContainerClosePacket -> if (handler.close(packet.getContainerId())) null else packet
        is ServerboundSetCreativeModeSlotPacket -> creative(packet)
        else -> packet
    }

    private fun creative(packet: ServerboundSetCreativeModeSlotPacket): ServerboundSetCreativeModeSlotPacket {
        if (player.gameMode != GameMode.CREATIVE) return packet
        val original = handler.restore(packet.itemStack().toBukkit()) ?: return packet
        return ServerboundSetCreativeModeSlotPacket(packet.slotNum(), original.toNms())
    }

    private fun mode(input: ContainerInput): ClickMode = when (input) {
        ContainerInput.PICKUP -> ClickMode.PICKUP
        ContainerInput.QUICK_MOVE -> ClickMode.QUICK_MOVE
        ContainerInput.SWAP -> ClickMode.SWAP
        ContainerInput.CLONE -> ClickMode.CLONE
        ContainerInput.THROW -> ClickMode.THROW
        ContainerInput.QUICK_CRAFT -> ClickMode.DRAG
        ContainerInput.PICKUP_ALL -> ClickMode.PICKUP_ALL
    }

    @Suppress("UNCHECKED_CAST")
    private fun bundle(packet: ClientboundBundlePacket): ClientboundBundlePacket =
        ClientboundBundlePacket(
            packet.subPackets().mapNotNull { outgoing(it) as Packet<in ClientGamePacketListener>? },
        )

    @Suppress("UNCHECKED_CAST")
    private fun show(data: SynchedEntityData.DataValue<*>): SynchedEntityData.DataValue<*> {
        val stack = data.value() as? ItemStack ?: return data
        return SynchedEntityData.DataValue(data.id(), data.serializer() as EntityDataSerializer<ItemStack>, show(stack))
    }

    private fun show(stack: ItemStack): ItemStack {
        // Items of Redstone always have components of their own.
        if (stack.isEmpty || stack.componentsPatch.isEmpty) return stack
        val shown = handler.show(stack.toBukkit()) ?: return stack
        return shown.toNms()
    }
}
