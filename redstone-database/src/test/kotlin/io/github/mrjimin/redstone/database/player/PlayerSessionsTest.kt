package io.github.mrjimin.redstone.database.player

import io.github.mrjimin.redstone.database.DatabaseProperties
import io.github.mrjimin.redstone.database.Transactions
import io.github.mrjimin.redstone.database.createDataSource
import io.github.mrjimin.redstone.database.table.PlayerTable
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import java.nio.file.Files
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal object Points : PlayerTable("points") {
    val amount = integer("amount")
}

internal data class Wallet(val amount: Int)

internal class WalletRepository : PlayerRepository<Wallet>(Points) {
    override fun create(uuid: UUID) = Wallet(0)

    override fun read(row: ResultRow) = Wallet(row[Points.amount])

    override fun write(row: UpdateBuilder<*>, data: Wallet) {
        row[Points.amount] = data.amount
    }
}

class PlayerSessionsTest {
    private class Server(database: Database, clock: () -> Long) {
        val wallets = WalletRepository()
        val transactions = Transactions(database).also { wallets.transactions = it }
        val sessions = PlayerSessions(transactions, listOf(wallets), DatabaseProperties(), "test", clock)
    }

    private var now = 1_000_000L
    private val uuid = UUID.randomUUID()

    private fun twoServers(test: (Server, Server) -> Unit) {
        val folder = Files.createTempDirectory("redstone").toFile()
        createDataSource(DatabaseProperties(), folder, "test").use { dataSource ->
            val database = Database.connect(dataSource)
            Transactions(database).executeBlocking { SchemaUtils.create(Points, PlayerLocks) }
            test(Server(database) { now }, Server(database) { now })
        }
        folder.deleteRecursively()
    }

    private fun Server.join(uuid: UUID) {
        sessions.open(uuid)
        sessions.join(uuid)
    }

    private fun Server.leave(uuid: UUID) {
        sessions.quit(uuid)
        sessions.close(uuid)
    }

    @Test
    fun nextServerWaitsUntilTheDataIsSaved() = twoServers { a, b ->
        a.join(uuid)
        a.wallets.update(uuid) { it.copy(amount = 5) }

        assertEquals(false, b.sessions.open(uuid))
        b.sessions.join(uuid)
        assertNull(b.wallets[uuid])
        assertEquals(false, b.sessions.retry(uuid))

        a.leave(uuid)

        assertEquals(true, b.sessions.retry(uuid))
        assertEquals(Wallet(5), b.wallets[uuid])
        assertNull(a.wallets[uuid])
    }

    @Test
    fun aDeadServerLosesTheLockAndCannotOverwrite() = twoServers { a, b ->
        a.join(uuid)
        a.wallets.update(uuid) { it.copy(amount = 1) }
        now += 31_000
        b.join(uuid)
        b.wallets.update(uuid) { it.copy(amount = 9) }
        b.leave(uuid)
        b.join(uuid)

        assertEquals(true, runCatching { a.sessions.save(uuid) }.isFailure)
        assertNull(a.wallets[uuid])
        assertEquals(Wallet(9), b.wallets[uuid])
    }

    @Test
    fun heartbeatKeepsTheLock() = twoServers { a, b ->
        a.join(uuid)
        now += 20_000
        a.sessions.heartbeat()
        now += 20_000

        assertEquals(false, b.sessions.open(uuid))
    }

    @Test
    fun unlocksLoginsThatNeverJoined() = twoServers { a, b ->
        a.sessions.open(uuid)
        now += 31_000
        a.sessions.closeAbandoned { _, error -> throw error }
        now -= 31_000

        assertEquals(true, b.sessions.open(uuid))
    }

    @Test
    fun editsPlayersOnlyWhereItIsSafe() = twoServers { a, b ->
        assertEquals(Wallet(3), a.sessions.edit(uuid, a.wallets) { it.copy(amount = it.amount + 3) })
        b.join(uuid)
        assertEquals(Wallet(3), b.wallets[uuid])

        assertNull(a.sessions.edit(uuid, a.wallets) { it.copy(amount = 100) })
        assertEquals(Wallet(4), b.sessions.edit(uuid, b.wallets) { it.copy(amount = 4) })
        b.leave(uuid)
        a.join(uuid)
        assertEquals(Wallet(4), a.wallets[uuid])
    }
}
