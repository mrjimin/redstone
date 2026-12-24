package io.github.mrjimin.redstone.database.table

import io.github.mrjimin.redstone.database.DatabaseProperties
import io.github.mrjimin.redstone.database.Transactions
import io.github.mrjimin.redstone.database.createDataSource
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

private object OldShops : Table("shops") {
    val name = varchar("name", 32)
}

private object NewShops : Table("shops") {
    val name = varchar("name", 32)
    val level = integer("level").default(1)
    val owner = varchar("owner", 36).nullable()
}

class SchemaInitializerTest {
    @Test
    fun addsNewColumnsAndKeepsRows() {
        val folder = Files.createTempDirectory("redstone").toFile()

        createDataSource(DatabaseProperties(), folder, "test").use { dataSource ->
            val transactions = Transactions(Database.connect(dataSource))
            SchemaInitializer(transactions, listOf(OldShops)).update()
            transactions.executeBlocking { OldShops.insert { it[name] = "bakery" } }

            SchemaInitializer(transactions, listOf(NewShops)).update()
            SchemaInitializer(transactions, listOf(NewShops)).update()

            val row = transactions.executeBlocking { NewShops.selectAll().single() }
            assertEquals("bakery", row[NewShops.name])
            assertEquals(1, row[NewShops.level])
            assertEquals(null, row[NewShops.owner])
        }
        folder.deleteRecursively()
    }
}
