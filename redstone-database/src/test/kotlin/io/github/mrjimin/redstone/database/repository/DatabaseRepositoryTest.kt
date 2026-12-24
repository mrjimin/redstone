package io.github.mrjimin.redstone.database.repository

import io.github.mrjimin.redstone.context.RedstoneContext
import io.github.mrjimin.redstone.database.DatabaseProperties
import io.github.mrjimin.redstone.database.createDataSource
import io.github.mrjimin.redstone.database.table.SchemaInitializer
import io.github.mrjimin.redstone.database.Transactions
import kotlinx.coroutines.runBlocking
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

internal object Products : Table("products") {
    val name = varchar("name", 32)
}

internal class ProductRepository : DatabaseRepository() {
    suspend fun add(product: String) {
        query { Products.insert { it[name] = product } }
    }

    suspend fun count(): Long = query { Products.selectAll().count() }
}

class DatabaseRepositoryTest {
    @Test
    fun createsTablesAndRunsQueries() {
        val folder = Files.createTempDirectory("redstone").toFile()

        createDataSource(DatabaseProperties(), folder, "test").use { dataSource ->
            val context = RedstoneContext()
            context.registerSingleton(Transactions(Database.connect(dataSource)), "transactions")
            context.register(Products::class, SchemaInitializer::class, RepositoryInjector::class, ProductRepository::class)
            context.refresh()
            val products = context.get<ProductRepository>()

            runBlocking {
                products.add("apple")
                assertEquals(1L, products.count())
            }
        }
        folder.deleteRecursively()
    }
}
