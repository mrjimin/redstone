package io.github.mrjimin.redstone.nms.v26_3.player

import io.netty.channel.Channel
import net.minecraft.network.protocol.Packet
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player

internal val Player.channel: Channel get() = (this as CraftPlayer).handle.connection.connection.channel

internal fun Player.send(packet: Packet<*>) {
    (this as CraftPlayer).handle.connection.connection.send(packet)
}
