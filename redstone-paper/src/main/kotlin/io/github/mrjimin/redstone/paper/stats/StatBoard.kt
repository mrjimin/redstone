package io.github.mrjimin.redstone.paper.stats

import io.github.mrjimin.redstone.paper.data.writeAtomically
import java.io.File
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** The values of every statistic and period, kept in a tab separated [file] when there is one. */
internal class StatBoard(
    private val file: File?,
    private val today: () -> LocalDate = LocalDate::now,
) {
    private data class Cell(val stamp: String, val value: Double)

    private val cells = ConcurrentHashMap<Pair<String, StatPeriod>, ConcurrentHashMap<UUID, Cell>>()
    private val names = ConcurrentHashMap<UUID, String>()
    @Volatile private var dirty = false

    init {
        file?.takeIf { it.isFile }?.forEachLine { runCatching { read(it.split('\t')) } }
    }

    private fun read(parts: List<String>) {
        if (parts.first() == "name") {
            names[UUID.fromString(parts[1])] = parts[2]
        } else {
            val (stat, period, stamp, uuid, value) = parts
            column(stat, StatPeriod.valueOf(period))[UUID.fromString(uuid)] = Cell(stamp, value.toDouble())
        }
    }

    fun add(uuid: UUID, name: String?, stat: String, amount: Double) =
        update(uuid, name, stat, amount) { it + amount }

    fun set(uuid: UUID, name: String?, stat: String, value: Double) = update(uuid, name, stat, value) { value }

    fun value(uuid: UUID, stat: String, period: StatPeriod): Double {
        val cell = cells[stat to period]?.get(uuid) ?: return 0.0
        return if (cell.stamp == period.stamp(today())) cell.value else 0.0
    }

    /** The highest values first. */
    fun ranking(stat: String, period: StatPeriod): List<Rank> {
        val stamp = period.stamp(today())
        return cells[stat to period].orEmpty().entries
            .filter { it.value.stamp == stamp }
            .map { Triple(it.key, names[it.key] ?: it.key.toString().take(8), it.value.value) }
            .sortedWith(compareByDescending<Triple<UUID, String, Double>> { it.third }.thenBy { it.second })
            .mapIndexed { index, (uuid, name, value) -> Rank(index + 1, uuid, name, value) }
    }

    private fun update(uuid: UUID, name: String?, stat: String, amount: Double, change: (Double) -> Double) {
        require(STAT.matches(stat)) { "A statistic is made of a-z, 0-9, _ and -: $stat" }
        require(amount.isFinite()) { "The amount must be a number" }
        if (name != null) names[uuid] = name
        val now = today()
        StatPeriod.entries.forEach { period ->
            val stamp = period.stamp(now)
            column(stat, period).compute(uuid) { _, old ->
                Cell(stamp, change(if (old?.stamp == stamp) old.value else 0.0))
            }
        }
        dirty = true
    }

    private fun column(stat: String, period: StatPeriod) = cells.getOrPut(stat to period) { ConcurrentHashMap() }

    @Synchronized
    fun save() {
        val target = file ?: return
        if (!dirty) return
        dirty = false
        val now = today()
        val text = StringBuilder()
        names.forEach { (uuid, name) -> text.append("name\t$uuid\t$name\n") }
        cells.forEach { (key, column) ->
            val (stat, period) = key
            val stamp = period.stamp(now)
            column.forEach { (uuid, cell) ->
                if (cell.stamp == stamp) text.append("$stat\t$period\t$stamp\t$uuid\t${cell.value}\n")
            }
        }
        writeAtomically(target, text.toString())
    }

    private companion object {
        val STAT = Regex("[a-z0-9_-]+")
    }
}
