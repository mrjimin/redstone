package io.github.mrjimin.redstone.exposed.player

import io.github.mrjimin.redstone.exposed.ExposedTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Per-player data that is loaded before the player joins and saved on quit, periodically and on shutdown.
 *
 * [T] must be immutable, such as a data class of `val`s, and changed through [update].
 */
abstract class PlayerDataRepository<T : Any>(private val exposed: ExposedTemplate) {
    private enum class State { LOADING, ONLINE, OFFLINE }

    private class Entry<T>(@Volatile var data: T, @Volatile var saved: T?) {
        @Volatile var state = State.LOADING
        @Volatile var openedAt = System.currentTimeMillis()
        val writing = ReentrantLock()
    }

    private val entries = ConcurrentHashMap<UUID, Entry<T>>()

    /** Returns null when no data exists for the player. */
    protected abstract fun JdbcTransaction.load(uuid: UUID): T?

    protected abstract fun create(uuid: UUID): T

    protected abstract fun JdbcTransaction.save(uuid: UUID, data: T)

    operator fun get(uuid: UUID): T? = entries[uuid]?.data

    fun update(uuid: UUID, change: (T) -> T): T? =
        entries.computeIfPresent(uuid) { _, entry -> entry.apply { data = change(data) } }?.data

    suspend fun saveNow(uuid: UUID) {
        withContext(Dispatchers.IO) { flush(uuid) }
    }

    internal fun open(uuid: UUID) {
        val cached = entries.computeIfPresent(uuid) { _, entry ->
            entry.apply {
                state = State.LOADING
                openedAt = System.currentTimeMillis()
            }
        }
        if (cached != null) return

        val loaded = exposed.executeBlocking { load(uuid) }
        entries.putIfAbsent(uuid, Entry(loaded ?: create(uuid), loaded))
    }

    internal fun join(uuid: UUID) {
        if (!entries.containsKey(uuid)) open(uuid)
        entries[uuid]?.state = State.ONLINE
    }

    internal fun quit(uuid: UUID) {
        entries[uuid]?.state = State.OFFLINE
    }

    internal fun flush(uuid: UUID) {
        val entry = entries[uuid] ?: return
        entry.writing.withLock {
            val data = entry.data
            if (data !== entry.saved) {
                exposed.executeBlocking { save(uuid, data) }
                entry.saved = data
            }
        }
        entries.computeIfPresent(uuid) { _, current ->
            current.takeUnless { it.state == State.OFFLINE && it.data === it.saved }
        }
    }

    /** Saves everyone and forgets logins that never reached the server. */
    internal fun flushAll(onError: (UUID, Throwable) -> Unit) {
        val abandonedBefore = System.currentTimeMillis() - ABANDONED_MILLIS
        entries.forEach { (uuid, entry) ->
            if (entry.state == State.LOADING && entry.openedAt < abandonedBefore) entry.state = State.OFFLINE
            runCatching { flush(uuid) }.onFailure { onError(uuid, it) }
        }
    }

    private companion object {
        const val ABANDONED_MILLIS = 60_000L
    }
}
