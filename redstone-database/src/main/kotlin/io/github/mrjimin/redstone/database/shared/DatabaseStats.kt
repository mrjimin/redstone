package io.github.mrjimin.redstone.database.shared

import io.github.mrjimin.redstone.database.Transactions
import io.github.mrjimin.redstone.paper.stats.SharedStats
import io.github.mrjimin.redstone.paper.stats.StatChange
import io.github.mrjimin.redstone.paper.stats.StatPeriod
import io.github.mrjimin.redstone.paper.stats.StatValue
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

internal class DatabaseStats(
    private val transactions: Transactions,
    private val pluginName: String,
) : SharedStats {
    override fun save(changes: List<StatChange>) {
        transactions.executeBlocking { changes.forEach(::write) }
    }

    override fun load(stamps: Map<StatPeriod, String>): List<StatValue> = transactions.executeBlocking {
        StatRows.selectAll()
            .where { (StatRows.plugin eq pluginName) and (StatRows.stamp inList stamps.values) }
            .mapNotNull { row ->
                val period = StatPeriod.entries.find { it.name == row[StatRows.span] } ?: return@mapNotNull null
                if (stamps[period] != row[StatRows.stamp]) return@mapNotNull null
                StatValue(
                    row[StatRows.player],
                    row[StatRows.name],
                    row[StatRows.stat],
                    period,
                    row[StatRows.stamp],
                    row[StatRows.amount],
                )
            }
    }

    // Each step is a single statement, so that another server cannot lose a value in between.
    private fun write(change: StatChange) {
        val value = change.value
        fun key() = (StatRows.plugin eq pluginName) and (StatRows.stat eq value.stat) and
            (StatRows.span eq value.period.name) and (StatRows.player eq value.player)

        fun addToSamePeriod(): Boolean = StatRows.update({ key() and (StatRows.stamp eq value.stamp) }) {
            if (change.kind == StatChange.Kind.ADD) it[StatRows.amount] = StatRows.amount + value.value
            else it[StatRows.amount] = value.value
            it[StatRows.name] = value.name
        } > 0

        fun replaceOldPeriod(): Boolean = StatRows.update({ key() and (StatRows.stamp neq value.stamp) }) {
            it[StatRows.stamp] = value.stamp
            it[StatRows.amount] = value.value
            it[StatRows.name] = value.name
        } > 0

        fun insert(): Boolean = StatRows.insertIgnore {
            it[plugin] = pluginName
            it[stat] = value.stat
            it[span] = value.period.name
            it[player] = value.player
            it[name] = value.name
            it[stamp] = value.stamp
            it[amount] = value.value
        }.insertedCount > 0

        if (change.kind == StatChange.Kind.IMPORT) {
            if (!insert()) replaceOldPeriod()
            return
        }
        if (addToSamePeriod() || replaceOldPeriod() || insert()) return
        // Another server inserted the row just now.
        addToSamePeriod()
    }
}
