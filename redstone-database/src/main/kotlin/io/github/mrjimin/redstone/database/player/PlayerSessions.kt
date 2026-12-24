package io.github.mrjimin.redstone.database.player

import io.github.mrjimin.redstone.database.DatabaseProperties
import io.github.mrjimin.redstone.database.Transactions
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.update
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Loads and saves all [PlayerDataRepository] beans of a player together.
 *
 * Data is only read or written while this server holds the lock of the player, so servers behind
 * a proxy that share a database never overwrite each other with old values.
 * Every function blocks and must not run on the main thread, except during startup and shutdown.
 */
internal class PlayerSessions(
    private val transactions: Transactions,
    private val repositories: List<PlayerDataRepository<*>>,
    private val properties: DatabaseProperties,
    private val pluginName: String,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private class Session(@Volatile var openedAt: Long) {
        @Volatile var online = false
        @Volatile var loaded = false
    }

    private val server = UUID.randomUUID().toString()
    private val sessions = ConcurrentHashMap<UUID, Session>()
    private val stripes = Array(64) { ReentrantLock() }

    init {
        repositories.forEach { it.sessions = this }
    }

    val enabled get() = repositories.isNotEmpty()

    fun isLoaded(uuid: UUID) = sessions[uuid]?.loaded == true

    /** Called before the player joins. Returns false while another server still holds the player. */
    fun open(uuid: UUID): Boolean = locked(uuid) {
        val session = sessions.getOrPut(uuid) { Session(clock()) }
        session.openedAt = clock()
        load(uuid, session)
    }

    fun join(uuid: UUID): Boolean = locked(uuid) {
        val session = sessions.getOrPut(uuid) { Session(clock()) }
        session.online = true
        session.loaded
    }

    /**
     * Tries again for a player who joined while another server was still saving.
     * True only for the call that loaded the data.
     */
    fun retry(uuid: UUID): Boolean = locked(uuid) {
        val session = sessions[uuid]?.takeIf { it.online && !it.loaded } ?: return@locked false
        load(uuid, session)
    }

    fun isWaiting(uuid: UUID) = sessions[uuid]?.let { it.online && !it.loaded } == true

    fun quit(uuid: UUID) {
        sessions[uuid]?.online = false
    }

    /** Saves and unlocks a player who left. The data stays in memory when saving fails. */
    fun close(uuid: UUID) = locked(uuid) {
        val session = sessions[uuid]
        if (session != null && !session.online) {
            if (session.loaded) {
                write(uuid)
                repositories.forEach { it.forget(uuid) }
                unlock(uuid)
            }
            sessions.remove(uuid)
        }
    }

    fun save(uuid: UUID) = locked(uuid) {
        if (isLoaded(uuid)) write(uuid)
    }

    fun saveAll(onError: (UUID, Throwable) -> Unit) {
        sessions.keys.forEach { uuid -> runCatching { save(uuid) }.onFailure { onError(uuid, it) } }
    }

    /**
     * Retries players who left but could not be saved, and unlocks logins that never reached the server.
     */
    fun closeAbandoned(onError: (UUID, Throwable) -> Unit) {
        val before = clock() - ABANDONED_MILLIS
        sessions.filterValues { !it.online && it.openedAt < before }.keys
            .forEach { uuid -> runCatching { close(uuid) }.onFailure { onError(uuid, it) } }
    }

    /** Extends the locks of all loaded players. */
    fun heartbeat() {
        val held = sessions.filterValues { it.loaded }.keys.toList()
        if (held.isEmpty()) return
        transactions.executeBlocking {
            PlayerLocks.update({
                (PlayerLocks.plugin eq pluginName) and (PlayerLocks.server eq server) and (PlayerLocks.player inList held)
            }) { it[expiresAt] = expiry() }
        }
    }

    fun shutdown(onError: (UUID, Throwable) -> Unit) {
        sessions.keys.toList().forEach { uuid ->
            sessions[uuid]?.online = false
            runCatching { close(uuid) }.onFailure { onError(uuid, it) }
        }
    }

    /** Changes the data of a player who is not on this server. Returns null if another server holds it. */
    fun <T : Any> edit(uuid: UUID, repository: PlayerDataRepository<T>, change: (T) -> T): T? = locked(uuid) {
        if (isLoaded(uuid)) return@locked repository.update(uuid, change)
        if (!lock(uuid)) return@locked null
        try {
            transactions.executeBlocking {
                check(renew(uuid)) { "Lost the lock of $uuid" }
                repository.modify(this, uuid, change)
            }
        } finally {
            unlock(uuid)
        }
    }

    private fun load(uuid: UUID, session: Session): Boolean {
        if (session.loaded) return true
        if (!lock(uuid)) return false
        try {
            transactions.executeBlocking { repositories.forEach { it.read(this, uuid) } }
        } catch (e: Throwable) {
            repositories.forEach { it.forget(uuid) }
            unlock(uuid)
            throw e
        }
        session.loaded = true
        return true
    }

    /** All repositories are saved in one transaction. */
    private fun write(uuid: UUID) {
        val changed = repositories.filter { it.isChanged(uuid) }
        if (changed.isEmpty()) return

        val written = transactions.executeBlocking {
            if (renew(uuid)) changed.map { it.write(this, uuid) } else null
        }
        if (written == null) {
            discard(uuid)
            error("Another server took over $uuid, so its data was not saved")
        }
        written.forEach { it() }
    }

    /** The data in memory is older than the database and must not be used again. */
    private fun discard(uuid: UUID) {
        repositories.forEach { it.forget(uuid) }
        sessions[uuid]?.loaded = false
    }

    private fun lock(uuid: UUID): Boolean = transactions.executeBlocking {
        val taken = PlayerLocks.update({
            (PlayerLocks.player eq uuid) and (PlayerLocks.plugin eq pluginName) and
                ((PlayerLocks.server eq this@PlayerSessions.server) or (PlayerLocks.expiresAt less clock()))
        }) {
            it[server] = this@PlayerSessions.server
            it[expiresAt] = expiry()
        }
        taken > 0 || PlayerLocks.insertIgnore {
            it[player] = uuid
            it[plugin] = pluginName
            it[server] = this@PlayerSessions.server
            it[expiresAt] = expiry()
        }.insertedCount > 0
    }

    /** Must run in the transaction that writes, so that the lock cannot change in between. */
    private fun renew(uuid: UUID): Boolean =
        PlayerLocks.update({
            (PlayerLocks.player eq uuid) and (PlayerLocks.plugin eq pluginName) and (PlayerLocks.server eq server)
        }) { it[expiresAt] = expiry() } > 0

    private fun unlock(uuid: UUID) {
        transactions.executeBlocking {
            PlayerLocks.deleteWhere {
                (player eq uuid) and (plugin eq pluginName) and (server eq this@PlayerSessions.server)
            }
        }
    }

    private fun expiry() = clock() + properties.lockSeconds * 1000

    private inline fun <R> locked(uuid: UUID, block: () -> R): R =
        stripes[Math.floorMod(uuid.hashCode(), stripes.size)].withLock(block)

    private companion object {
        const val ABANDONED_MILLIS = 30_000L
    }
}
