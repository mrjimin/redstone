package io.github.mrjimin.redstone.paper.stats

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.paper.data.retire
import io.github.mrjimin.redstone.paper.data.saveEveryMinute
import kotlinx.coroutines.CoroutineScope
import org.bukkit.OfflinePlayer
import org.bukkit.plugin.java.JavaPlugin
import java.io.File

/**
 * Counted values of players and their leaderboards, saved in `data/stats.tsv` of this server.
 * With redstone-database they are saved in the database, and servers that share it share them.
 *
 * A statistic is a name made of `a-z`, `0-9`, `_` and `-`. Days change in the time zone of the server.
 */
class Stats internal constructor(
    private val plugin: JavaPlugin,
    @Qualifier("redstoneScope") private val scope: CoroutineScope,
) {
    private val file = File(plugin.dataFolder, "data/stats.tsv")
    internal val board = StatBoard(file)

    /** Keeps the values in [storage] instead of the file of this server. Blocks while it reads them. */
    fun share(storage: SharedStats) {
        board.share(storage)
        file.retire()
    }

    /** Writes and reads shared values now. Blocks, and does nothing without a shared storage. */
    fun sync() = board.sync()

    /** Adds [amount] to every period. */
    fun add(player: OfflinePlayer, stat: String, amount: Double = 1.0) =
        board.add(player.uniqueId, player.name, stat, amount)

    /** Replaces the value of every period, for a value that is not counted. */
    fun set(player: OfflinePlayer, stat: String, value: Double) =
        board.set(player.uniqueId, player.name, stat, value)

    fun get(player: OfflinePlayer, stat: String, period: StatPeriod = StatPeriod.TOTAL): Double =
        board.value(player.uniqueId, stat, period)

    fun top(stat: String, period: StatPeriod = StatPeriod.TOTAL, limit: Int = 10): List<Rank> =
        board.ranking(stat, period).take(limit)

    /** Null when the player has no value in this period. */
    fun rank(player: OfflinePlayer, stat: String, period: StatPeriod = StatPeriod.TOTAL): Rank? =
        board.ranking(stat, period).find { it.uuid == player.uniqueId }

    @PostConstruct
    fun schedule() = scope.saveEveryMinute(plugin.logger, board::save)

    @PreDestroy
    fun stop() = board.save()
}
