package io.github.mrjimin.redstone.paper.text

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage

private val legacyCode = Regex("[&§](#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-OR])")

private val spigotHex = Regex("[&§]x((?:[&§][0-9a-fA-F]){6})")

private val colors = mapOf(
    '0' to "black", '1' to "dark_blue", '2' to "dark_green", '3' to "dark_aqua",
    '4' to "dark_red", '5' to "dark_purple", '6' to "gold", '7' to "gray",
    '8' to "dark_gray", '9' to "blue", 'a' to "green", 'b' to "aqua",
    'c' to "red", 'd' to "light_purple", 'e' to "yellow", 'f' to "white",
)

private val decorations = mapOf(
    'k' to "obfuscated", 'l' to "bold", 'm' to "strikethrough", 'n' to "underlined", 'o' to "italic",
)

/**
 * Parses MiniMessage tags and legacy codes such as `&a`, `§l` or `&#ff5555`.
 *
 * Tags are interpreted, so do not pass text typed by players.
 */
fun String.toMMComponent(): Component = MiniMessage.miniMessage().deserialize(legacyToMiniMessage(this))

internal fun legacyToMiniMessage(text: String): String {
    val open = mutableListOf<String>()

    fun closeDecorations(): String {
        val closing = open.asReversed().joinToString("") { "</$it>" }
        open.clear()
        return closing
    }

    val hex = spigotHex.replace(text) { match -> "&#" + match.groupValues[1].filterIndexed { i, _ -> i % 2 == 1 } }

    return legacyCode.replace(hex) { match ->
        val code = match.groupValues[1]
        when (val key = code.first().lowercaseChar()) {
            '#' -> closeDecorations() + "<$code>"
            'r' -> {
                open.clear()
                "<reset>"
            }
            else -> colors[key]?.let { closeDecorations() + "<$it>" }
                ?: decorations.getValue(key).let {
                    open += it
                    "<$it>"
                }
        }
    }
}
