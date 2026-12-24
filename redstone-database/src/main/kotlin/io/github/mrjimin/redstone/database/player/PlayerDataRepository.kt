package io.github.mrjimin.redstone.database.player

import io.github.mrjimin.redstone.database.repository.DatabaseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Data of online players, kept in memory and saved on quit, periodically and on shutdown.
 *
 * [T] must be immutable, such as a data class of `val`s, and changed through [update].
 * Use [PlayerRepository] when the data is one row of a [io.github.mrjimin.redstone.database.table.PlayerTable].
 */
abstract class PlayerDataRepository<T : Any> : DatabaseRepository() {
    private class Entry<T>(@Volatile var data: T, @Volatile var saved: T?)

    private val entries = ConcurrentHashMap<UUID, Entry<T>>()
    internal lateinit var sessions: PlayerSessions

    /** Returns null when no data exists for the player. */
    protected abstract fun JdbcTransaction.load(uuid: UUID): T?

    protected abstract fun create(uuid: UUID): T

    protected abstract fun JdbcTransaction.save(uuid: UUID, data: T)

    /** Null while the player is not loaded on this server. */
    operator fun get(uuid: UUID): T? = if (isLoaded(uuid)) entries[uuid]?.data else null

    fun isLoaded(uuid: UUID): Boolean = ::sessions.isInitialized && sessions.isLoaded(uuid)

    fun update(uuid: UUID, change: (T) -> T): T? {
        if (!isLoaded(uuid)) return null
        return entries.computeIfPresent(uuid) { _, entry -> entry.apply { data = change(data) } }?.data
    }

    suspend fun saveNow(uuid: UUID) = withContext(Dispatchers.IO) { sessions.save(uuid) }

    /**
     * Reads the data of any player. Returns null when none is saved.
     * The value can be old while the player is on another server.
     */
    suspend fun find(uuid: UUID): T? = get(uuid) ?: query { load(uuid) }

    /**
     * Changes the data of any player, online or not.
     * Returns null when the player is on another server, and nothing changes then.
     */
    suspend fun edit(uuid: UUID, change: (T) -> T): T? =
        withContext(Dispatchers.IO) { sessions.edit(uuid, this@PlayerDataRepository, change) }

    internal fun read(transaction: JdbcTransaction, uuid: UUID) {
        val loaded = transaction.load(uuid)
        entries[uuid] = Entry(loaded ?: create(uuid), loaded)
    }

    internal fun isChanged(uuid: UUID) = entries[uuid]?.let { it.data !== it.saved } == true

    /** Returns what to run after the transaction commits. */
    internal fun write(transaction: JdbcTransaction, uuid: UUID): () -> Unit {
        val entry = entries.getValue(uuid)
        val data = entry.data
        transaction.save(uuid, data)
        return { entry.saved = data }
    }

    internal fun modify(transaction: JdbcTransaction, uuid: UUID, change: (T) -> T): T {
        val data = change(transaction.load(uuid) ?: create(uuid))
        transaction.save(uuid, data)
        return data
    }

    internal fun forget(uuid: UUID) {
        entries.remove(uuid)
    }
}
