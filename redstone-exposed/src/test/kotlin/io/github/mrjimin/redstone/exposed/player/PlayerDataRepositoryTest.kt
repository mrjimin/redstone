package io.github.mrjimin.redstone.exposed.player

import io.github.mrjimin.redstone.exposed.DatabaseProperties
import io.github.mrjimin.redstone.exposed.ExposedTemplate
import io.github.mrjimin.redstone.exposed.createDataSource
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable
import org.jetbrains.exposed.v1.dao.java.UUIDEntity
import org.jetbrains.exposed.v1.dao.java.UUIDEntityClass
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import java.nio.file.Files
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal object Points : UUIDTable("points") {
    val amount = integer("amount")
}

internal class Point(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<Point>(Points)

    var amount by Points.amount
}

private data class Wallet(val amount: Int)

private class WalletRepository(exposed: ExposedTemplate) : PlayerDataRepository<Wallet>(exposed) {
    override fun JdbcTransaction.load(uuid: UUID) = Point.findById(uuid)?.let { Wallet(it.amount) }

    override fun create(uuid: UUID) = Wallet(0)

    override fun JdbcTransaction.save(uuid: UUID, data: Wallet) {
        val point = Point.findById(uuid)
        if (point == null) Point.new(uuid) { amount = data.amount } else point.amount = data.amount
    }
}

class PlayerDataRepositoryTest {
    @Test
    fun savesOnQuitAndLoadsAgain() {
        val folder = Files.createTempDirectory("redstone").toFile()

        createDataSource(DatabaseProperties(), folder, "test").use { dataSource ->
            val exposed = ExposedTemplate(Database.connect(dataSource), listOf(Points))
            exposed.createMissingTables()
            val uuid = UUID.randomUUID()

            val wallets = WalletRepository(exposed)
            wallets.open(uuid)
            wallets.join(uuid)
            wallets.update(uuid) { it.copy(amount = 5) }
            wallets.quit(uuid)
            wallets.open(uuid)
            assertEquals(Wallet(5), wallets[uuid])

            wallets.join(uuid)
            wallets.quit(uuid)
            wallets.flush(uuid)
            assertNull(wallets[uuid])

            val reloaded = WalletRepository(exposed)
            reloaded.open(uuid)
            assertEquals(Wallet(5), reloaded[uuid])
        }
        folder.deleteRecursively()
    }
}
