package io.github.mrjimin.redstone.paper.error

import org.bukkit.command.CommandSender

/**
 * @property source where the error happened, such as `HomeCommand.add`
 * @property sender the command sender, or null outside commands
 */
data class ErrorContext(val source: String, val sender: CommandSender? = null)
