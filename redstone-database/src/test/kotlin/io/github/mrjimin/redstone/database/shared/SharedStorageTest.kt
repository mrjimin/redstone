package io.github.mrjimin.redstone.database.shared

import io.github.mrjimin.redstone.database.DatabaseProperties
import io.github.mrjimin.redstone.database.DatabaseType
import io.github.mrjimin.redstone.database.Transactions
import io.github.mrjimin.redstone.database.createDataSource
import io.github.mrjimin.redstone.database.player.PlayerLocks
import io.github.mrjimin.redstone.database.table.SchemaInitializer
import io.github.mrjimin.redstone.paper.cooldown.CooldownChange
import io.github.mrjimin.redstone.paper.stats.StatChange
import io.github.mrjimin.redstone.paper.stats.StatPeriod
import io.github.mrjimin.redstone.paper.stats.StatValue
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable
import java.nio.file.Files
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class SharedStorageTest {
    @Test
    fun sqlite() = check(DatabaseProperties())

    /** Needs the servers of the `database` job in the build workflow. */
    @Test
    @EnabledIfEnvironmentVariable(named = "REDSTONE_TEST_DATABASES", matches = "true")
    fun servers() {
        check(DatabaseProperties(DatabaseType.MYSQL, password = "test"))
        check(DatabaseProperties(DatabaseType.MARIADB, port = 3307, password = "test"))
        check(DatabaseProperties(DatabaseType.POSTGRESQL, password = "test"))
    }

    private fun check(properties: DatabaseProperties) {
        val folder = Files.createTempDirectory("redstone").toFile()
        createDataSource(properties, folder, "test").use { dataSource ->
            val transactions = Transactions(Database.connect(dataSource))
            transactions.executeBlocking { SchemaUtils.drop(StatRows, CooldownRows, PlayerLocks) }
            val schema = SchemaInitializer(transactions, listOf(StatRows, CooldownRows, PlayerLocks))
            // The second start finds the tables.
            schema.update()
            schema.update()

            stats(DatabaseStats(transactions, "test"))
            cooldowns(DatabaseCooldowns(transactions, "test") { 1_000 })
        }
        folder.deleteRecursively()
    }

    private fun stats(storage: DatabaseStats) {
        val player = UUID.randomUUID()
        val stamps = mapOf(StatPeriod.TOTAL to "-", StatPeriod.DAILY to "2026-01-02")
        fun total(value: Double) = StatValue(player, "Steve", "kills", StatPeriod.TOTAL, "-", value)
        fun load(period: StatPeriod) = storage.load(stamps).filter { it.period == period }.map { it.value }

        storage.save(listOf(StatChange(total(2.0), StatChange.Kind.ADD)))
        storage.save(listOf(StatChange(total(3.0), StatChange.Kind.ADD)))
        storage.save(listOf(StatChange(total(100.0), StatChange.Kind.IMPORT)))
        assertEquals(listOf(5.0), load(StatPeriod.TOTAL))
        storage.save(listOf(StatChange(total(1.0), StatChange.Kind.SET)))
        assertEquals(listOf(1.0), load(StatPeriod.TOTAL))

        val yesterday = StatValue(player, "Steve", "kills", StatPeriod.DAILY, "2026-01-01", 7.0)
        storage.save(listOf(StatChange(yesterday, StatChange.Kind.ADD)))
        assertEquals(emptyList(), load(StatPeriod.DAILY))
        storage.save(listOf(StatChange(yesterday.copy(stamp = "2026-01-02", value = 2.0), StatChange.Kind.ADD)))
        assertEquals(listOf(2.0), load(StatPeriod.DAILY))
    }

    private fun cooldowns(storage: DatabaseCooldowns) {
        storage.save(listOf(CooldownChange("Steve", "home", 5_000), CooldownChange("Alex", "home", 500)))
        assertEquals(listOf(CooldownChange("Steve", "home", 5_000)), storage.load())
        storage.save(listOf(CooldownChange("Steve", "home", 9_000)))
        assertEquals(listOf(9_000L), storage.load(listOf("Steve")).map { it.until })
        storage.save(listOf(CooldownChange("Steve", "home", 0)))
        assertEquals(emptyList(), storage.load())
        storage.clean()
    }
}
