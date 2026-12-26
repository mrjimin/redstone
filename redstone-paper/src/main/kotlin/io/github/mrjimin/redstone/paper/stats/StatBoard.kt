package io.github.mrjimin.redstone.paper.stats

import io.github.mrjimin.redstone.paper.data.writeAtomically
import java.io.File
import java.time.LocalDate
import java.util.*
import java.util.concurrent.ConcurrentHashMap

/** The values of every statistic and period, kept in a tab separated [file] when there is one. */
internal class StatBoard(
    private val file: File?,
    private val today: () -> LocalDate = LocalDate::now,
) {
    private data class Cell(val stamp: String, val value: Double)

    private data class Key(val uuid: UUID, val stat: String, val period: StatPeriod)

    // Replaced as a whole after loading, so that readers never see it half filled.
    @Volatile
    private var cells = ConcurrentHashMap<Pair<String, StatPeriod>, ConcurrentHashMap<UUID, Cell>>()
    private val names = ConcurrentHashMap<UUID, String>()
    @Volatile private var dirty = false

    private var shared: SharedStats? = null

    /** What [shared] does not know yet. Guarded by this. */
    private val pending = LinkedHashMap<Key, StatChange>()
    private val syncing = Any()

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
        update(uuid, name, stat, amount, StatChange.Kind.ADD)

    fun set(uuid: UUID, name: String?, stat: String, value: Double) =
        update(uuid, name, stat, value, StatChange.Kind.SET)

    /** From now on the values live in [storage]. Those of the file are written there unless it has newer ones. */
    fun share(storage: SharedStats) {
        synchronized(this) {
            val now = today()
            cells.forEach { (key, column) ->
                val (stat, period) = key
                val stamp = period.stamp(now)
                column.forEach { (uuid, cell) ->
                    if (cell.stamp != stamp) return@forEach
                    val value = StatValue(uuid, names[uuid], stat, period, stamp, cell.value)
                    pending[Key(uuid, stat, period)] = StatChange(value, StatChange.Kind.IMPORT)
                }
            }
            shared = storage
        }
        sync()
    }

    /** Writes what changed and reads the values of every server. Blocks. */
    fun sync() {
        val storage = shared ?: return
        synchronized(syncing) {
            flush(storage)
            val now = today()
            val loaded = storage.load(StatPeriod.entries.associateWith { it.stamp(now) })
            synchronized(this) {
                val fresh = ConcurrentHashMap<Pair<String, StatPeriod>, ConcurrentHashMap<UUID, Cell>>()
                loaded.forEach {
                    it.name?.let { name -> names[it.player] = name }
                    fresh.getOrPut(it.stat to it.period) { ConcurrentHashMap() }[it.player] = Cell(it.stamp, it.value)
                }
                // Changes made while loading are not in what was read.
                pending.values.forEach { change ->
                    val value = change.value
                    val column = fresh.getOrPut(value.stat to value.period) { ConcurrentHashMap() }
                    val old = column[value.player]?.takeIf { it.stamp == value.stamp }?.value ?: 0.0
                    val total = if (change.kind == StatChange.Kind.ADD) old + value.value else value.value
                    column[value.player] = Cell(value.stamp, total)
                }
                cells = fresh
            }
        }
    }

    private fun flush(storage: SharedStats) {
        val batch = synchronized(this) { pending.values.toList().also { pending.clear() } }
        if (batch.isEmpty()) return
        try {
            storage.save(batch)
        } catch (e: Throwable) {
            // Kept for the next time, before what happened since.
            synchronized(this) {
                batch.forEach { old ->
                    val key = Key(old.value.player, old.value.stat, old.value.period)
                    val newer = pending[key]
                    pending[key] = if (newer == null) old else merge(old, newer)
                }
            }
            throw e
        }
    }

    private fun merge(old: StatChange, newer: StatChange): StatChange {
        if (newer.kind != StatChange.Kind.ADD || newer.value.stamp != old.value.stamp) return newer
        val kind = if (old.kind == StatChange.Kind.ADD) StatChange.Kind.ADD else StatChange.Kind.SET
        return StatChange(newer.value.copy(value = old.value.value + newer.value.value), kind)
    }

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

    @Synchronized
    private fun update(uuid: UUID, name: String?, stat: String, amount: Double, kind: StatChange.Kind) {
        require(STAT.matches(stat)) { "A statistic is made of up to 64 of a-z, 0-9, _ and -: $stat" }
        require(amount.isFinite()) { "The amount must be a number" }
        if (name != null) names[uuid] = name
        val now = today()
        StatPeriod.entries.forEach { period ->
            val stamp = period.stamp(now)
            column(stat, period).compute(uuid) { _, old ->
                val before = if (kind == StatChange.Kind.ADD && old?.stamp == stamp) old.value else 0.0
                Cell(stamp, before + amount)
            }
            if (shared != null) {
                val change = StatChange(StatValue(uuid, names[uuid], stat, period, stamp, amount), kind)
                val key = Key(uuid, stat, period)
                val waiting = pending[key]
                pending[key] = if (waiting == null) change else merge(waiting, change)
            }
        }
        dirty = true
    }

    private fun column(stat: String, period: StatPeriod) = cells.getOrPut(stat to period) { ConcurrentHashMap() }

    fun save() {
        val storage = shared
        // Nothing to write also means no connection is needed, such as while the plugin stops.
        if (storage != null) synchronized(syncing) { flush(storage) } else writeFile()
    }

    @Synchronized
    private fun writeFile() {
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
        val STAT = Regex("[a-z0-9_-]{1,64}")
    }
}
