package io.github.mrjimin.redstone.paper.command

import org.bukkit.command.CommandSender

/** Sends the text `redstone.command.<key>` of the language files. */
internal fun interface CommandReply {
    fun send(sender: CommandSender, key: String, values: Map<String, Any>)
}
