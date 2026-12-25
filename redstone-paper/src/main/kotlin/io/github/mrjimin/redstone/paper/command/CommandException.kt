package io.github.mrjimin.redstone.paper.command

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer

/**
 * Stops a command and sends a message to the command sender.
 *
 * Pass a text of a `@Lang` interface to use the language of the sender. In a plain string, color codes
 * such as `&c` work and MiniMessage tags stay as text, so it may hold what a player typed.
 */
class CommandException : RuntimeException {
    internal val component: Component

    constructor(message: String) : super(message) {
        component = LegacyComponentSerializer.legacyAmpersand().deserialize(message.replace('§', '&'))
    }

    constructor(message: Component) : super(PlainTextComponentSerializer.plainText().serialize(message)) {
        component = message
    }
}
