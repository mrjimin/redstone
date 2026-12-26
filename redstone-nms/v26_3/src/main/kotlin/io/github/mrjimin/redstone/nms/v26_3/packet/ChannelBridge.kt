package io.github.mrjimin.redstone.nms.v26_3.packet

import io.github.mrjimin.redstone.nms.packet.PacketHandler
import io.netty.channel.ChannelDuplexHandler
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelPromise

/** Sits in the connection of one player. A packet that becomes null goes no further. */
internal class ChannelBridge(
    private val rewriter: PacketRewriter,
    private val handler: PacketHandler,
) : ChannelDuplexHandler() {
    override fun write(context: ChannelHandlerContext, message: Any, promise: ChannelPromise) {
        val packet = safely(message, rewriter::outgoing)
        if (packet == null) promise.trySuccess() else context.write(packet, promise)
    }

    override fun channelRead(context: ChannelHandlerContext, message: Any) {
        val packet = safely(message, rewriter::incoming) ?: return
        context.fireChannelRead(packet)
    }

    private fun safely(message: Any, rewrite: (Any) -> Any?): Any? = try {
        rewrite(message)
    } catch (e: Exception) {
        handler.failed(e)
        message
    } catch (e: LinkageError) {
        handler.failed(e)
        message
    }
}
