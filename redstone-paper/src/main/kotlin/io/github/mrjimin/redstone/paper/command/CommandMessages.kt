package io.github.mrjimin.redstone.paper.command

/** Register a component to replace the default messages. */
interface CommandMessages {
    fun noPermission(): String = "You don't have permission."
    fun playersOnly(): String = "Only players can use this command."
    fun consoleOnly(): String = "Only the console can use this command."
    fun unsupportedSender(): String = "You can't use this command."
    fun cooldown(seconds: Int): String = "Try again in $seconds seconds."
    fun invalidArgument(input: String): String = "Invalid value: $input"
    fun outOfRange(name: String, min: Long, max: Long): String = "$name must be between $min and $max."
    fun usage(usage: String): String = "Usage: $usage"
}

internal object DefaultCommandMessages : CommandMessages
