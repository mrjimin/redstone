package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.paper.stats.StatPeriod

/** What the entries of a `PAGE` item come from. */
internal sealed interface PageSource {
    /** `leaderboard <stat> <period>`, with `%rank%`, `%name%` and `%value%`. */
    data class Leaderboard(val stat: String, val period: StatPeriod) : PageSource

    /** `players`: the players who are online, with `%name%`. */
    data object Players : PageSource

    /** `items`: the registered items, with `%id%`. */
    data object Items : PageSource

    /** `list`: the maps of `entries`, with their keys. */
    data class Entries(val entries: List<Map<String, String>>) : PageSource
}

internal fun parseSource(text: String, entries: List<Map<*, *>>): PageSource {
    val words = text.trim().split(' ').filter { it.isNotEmpty() }
    return when (words.firstOrNull()?.lowercase()) {
        "leaderboard" -> {
            require(words.size in 2..3) { "write 'leaderboard <stat> <period>'" }
            val name = words.getOrNull(2) ?: "total"
            val period = requireNotNull(StatPeriod.entries.find { it.name.equals(name, ignoreCase = true) }) {
                "unknown period: $name"
            }
            PageSource.Leaderboard(words[1], period)
        }
        "players" -> PageSource.Players
        "items" -> PageSource.Items
        "list" -> {
            require(entries.isNotEmpty()) { "'list' needs entries" }
            PageSource.Entries(entries.map { entry -> entry.entries.associate { "${it.key}" to "${it.value}" } })
        }
        else -> throw IllegalArgumentException("unknown source: $text")
    }
}
