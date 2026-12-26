package io.github.mrjimin.redstone.paper.stats

import io.github.mrjimin.redstone.paper.annotation.Placeholder
import org.bukkit.OfflinePlayer

/** `%<plugin>_stats_value_…%`, `%<plugin>_stats_rank_…%` and `%<plugin>_stats_top_…%`. */
internal class StatPlaceholders(private val stats: Stats) {
    @Placeholder("stats_value")
    fun value(player: OfflinePlayer, argument: String): String =
        stats.board.resolve("value_$argument", player.uniqueId).orEmpty()

    @Placeholder("stats_rank")
    fun rank(player: OfflinePlayer, argument: String): String =
        stats.board.resolve("rank_$argument", player.uniqueId).orEmpty()

    @Placeholder("stats_top")
    fun top(argument: String): String = stats.board.resolve("top_$argument", null).orEmpty()
}
