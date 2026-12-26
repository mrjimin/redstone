package io.github.mrjimin.redstone.paper.cooldown

import io.github.mrjimin.redstone.paper.data.writeAtomically
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** Cooldowns by owner and key, kept in a tab separated [file] when there is one. */
internal class CooldownStore(
    private val file: File?,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val until = ConcurrentHashMap<Pair<String, String>, Long>()
    @Volatile private var dirty = false

    private var shared: SharedCooldowns? = null
    private var changed: () -> Unit = {}

    /** What [shared] does not know yet. Guarded by itself. */
    private val pending = LinkedHashMap<Pair<String, String>, Long>()
    private val syncing = Any()

    init {
        file?.takeIf { it.isFile }?.forEachLine { line ->
            val parts = line.split('\t')
            val end = parts.getOrNull(2)?.toLongOrNull()
            if (parts.size == 3 && end != null && end > clock()) until[parts[0] to parts[1]] = end
        }
    }

    /** Milliseconds left, or 0. */
    fun remaining(owner: String, key: String): Long = ((until[owner to key] ?: 0) - clock()).coerceAtLeast(0)

    fun start(owner: String, key: String, seconds: Long) {
        if (seconds <= 0) return
        val end = clock() + seconds * 1000
        until[owner to key] = end
        dirty = true
        publish(owner to key, end)
    }

    fun reset(owner: String, key: String) {
        if (until.remove(owner to key) == null) return
        dirty = true
        publish(owner to key, 0)
    }

    private fun publish(key: Pair<String, String>, end: Long) {
        if (shared == null) return
        synchronized(pending) { pending[key] = end }
        changed()
    }

    /**
     * From now on the cooldowns live in [storage], and [onChange] is called when there is something to write.
     * Running cooldowns of the file move there.
     */
    fun share(storage: SharedCooldowns, onChange: () -> Unit) {
        synchronized(pending) { until.forEach { (key, end) -> pending[key] = end } }
        shared = storage
        changed = onChange
        refresh()
    }

    /** Writes what changed. Blocks. */
    fun flush() {
        val storage = shared ?: return
        synchronized(syncing) {
            val batch = synchronized(pending) { LinkedHashMap(pending).also { pending.clear() } }
            if (batch.isEmpty()) return
            try {
                storage.save(batch.map { (key, end) -> CooldownChange(key.first, key.second, end) })
            } catch (e: Throwable) {
                synchronized(pending) { batch.forEach { (key, end) -> pending.putIfAbsent(key, end) } }
                throw e
            }
        }
    }

    /** Writes what changed and reads what other servers did, of [owners] or of everyone. Blocks. */
    fun refresh(owners: List<String>? = null) {
        val storage = shared ?: return
        synchronized(syncing) {
            flush()
            val loaded = storage.load(owners).associate { (it.owner to it.key) to it.until }
            synchronized(pending) {
                // Changes made while loading are not in what was read.
                until.keys.removeIf { (owners == null || it.first in owners) && it !in loaded && it !in pending }
                loaded.forEach { (key, end) -> if (key !in pending) until[key] = end }
            }
        }
    }

    /** Starts the cooldown and returns 0, or returns the milliseconds left. */
    @Synchronized
    fun tryUse(owner: String, key: String, seconds: Long): Long {
        val left = remaining(owner, key)
        if (left == 0L) start(owner, key, seconds)
        return left
    }

    fun save() {
        if (shared != null) flush() else writeFile()
    }

    @Synchronized
    private fun writeFile() {
        val target = file ?: return
        val now = clock()
        if (until.values.removeIf { it <= now }) dirty = true
        if (!dirty) return
        dirty = false
        writeAtomically(target, until.entries.joinToString("") { (key, end) -> "${key.first}\t${key.second}\t$end\n" })
    }
}
