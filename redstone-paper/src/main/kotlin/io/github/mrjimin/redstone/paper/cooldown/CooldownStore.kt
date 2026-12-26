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
        until[owner to key] = clock() + seconds * 1000
        dirty = true
    }

    fun reset(owner: String, key: String) {
        if (until.remove(owner to key) != null) dirty = true
    }

    /** Starts the cooldown and returns 0, or returns the milliseconds left. */
    @Synchronized
    fun tryUse(owner: String, key: String, seconds: Long): Long {
        val left = remaining(owner, key)
        if (left == 0L) start(owner, key, seconds)
        return left
    }

    @Synchronized
    fun save() {
        val target = file ?: return
        val now = clock()
        if (until.values.removeIf { it <= now }) dirty = true
        if (!dirty) return
        dirty = false
        writeAtomically(target, until.entries.joinToString("") { (key, end) -> "${key.first}\t${key.second}\t$end\n" })
    }
}
