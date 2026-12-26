package io.github.mrjimin.redstone.paper.message

import io.github.mrjimin.redstone.paper.text.legacyToMiniMessage
import net.kyori.adventure.text.minimessage.MiniMessage

private val token = Regex("%([A-Za-z0-9_-]+)%|%[A-Za-z0-9-]+_[^%\\s]+%|\\{([A-Za-z0-9_-]+)}")

/**
 * Fills `{name}` and `%name%` of a template in one pass, so that a value is never read as a placeholder.
 * Neither values nor PlaceholderAPI results can add MiniMessage tags.
 */
internal fun formatText(template: String, values: Map<String, Any?>, papi: (String) -> String?): String =
    token.replace(legacyToMiniMessage(template)) { match ->
        val brace = match.groups[2]?.value
        val value = values[brace ?: match.groups[1]?.value]
        if (value != null) {
            MiniMessage.miniMessage().escapeTags(value.toString())
        } else if (brace != null) {
            match.value
        } else {
            papi(match.value)?.let { legacyToMiniMessage(MiniMessage.miniMessage().escapeTags(it)) } ?: match.value
        }
    }
