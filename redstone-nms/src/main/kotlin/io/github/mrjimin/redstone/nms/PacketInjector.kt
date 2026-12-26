package io.github.mrjimin.redstone.nms

import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.netty.channel.Channel
import io.netty.channel.ChannelDuplexHandler
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelPromise
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player

/** Kept apart from the beans, so that reading those never loads classes of the server. */
internal object PacketInjector {
    fun inject(player: Player, name: String, items: ItemRegistry, onError: (Throwable) -> Unit) {
        val channel = channel(player)
        val rewriter = PacketRewriter(player, items)
        channel.eventLoop().execute {
            if (channel.pipeline().get(name) != null) channel.pipeline().remove(name)
            if (channel.pipeline().get("packet_handler") != null) {
                channel.pipeline().addBefore("packet_handler", name, Handler(rewriter, onError))
            }
        }
    }

    fun remove(player: Player, name: String) {
        val channel = channel(player)
        channel.eventLoop().execute {
            if (channel.pipeline().get(name) != null) channel.pipeline().remove(name)
        }
    }

    private fun channel(player: Player): Channel = (player as CraftPlayer).handle.connection.connection.channel

    private class Handler(
        private val rewriter: PacketRewriter,
        private val onError: (Throwable) -> Unit,
    ) : ChannelDuplexHandler() {
        override fun write(context: ChannelHandlerContext, message: Any, promise: ChannelPromise) {
            context.write(safely(message, rewriter::outgoing), promise)
        }

        override fun channelRead(context: ChannelHandlerContext, message: Any) {
            context.fireChannelRead(safely(message, rewriter::incoming))
        }

        private fun safely(message: Any, rewrite: (Any) -> Any): Any = try {
            rewrite(message)
        } catch (e: Exception) {
            onError(e)
            message
        } catch (e: LinkageError) {
            onError(e)
            message
        }
    }
}
