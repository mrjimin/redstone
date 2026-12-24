package io.github.mrjimin.redstone.exposed

import io.github.mrjimin.redstone.annotation.PostConstruct
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/** Runs transactions against the configured database. */
class ExposedTemplate(
    private val database: Database,
    private val tables: List<Table>,
) {
    @PostConstruct
    fun createMissingTables() {
        if (tables.isNotEmpty()) executeBlocking { SchemaUtils.create(*tables.toTypedArray()) }
    }

    suspend fun <T> execute(block: JdbcTransaction.() -> T): T =
        withContext(Dispatchers.IO) { executeBlocking(block) }

    fun <T> executeBlocking(block: JdbcTransaction.() -> T): T =
        transaction(database) { block() }
}
