package io.github.mrjimin.redstone.paper.message

import io.github.mrjimin.redstone.annotation.ConfigurationProperties

/** `redstone.lang` in application.yml. */
@ConfigurationProperties(prefix = "redstone.lang", file = "application.yml")
data class LangProperties(
    /**
     * Used for the console. A player reads their own language, then English, then this one.
     * Without an English file, a player of an unknown language reads this one.
     */
    var default: String = "en_us",
    /** Whether players see the language of their game client. */
    var useClientLocale: Boolean = true,
)
