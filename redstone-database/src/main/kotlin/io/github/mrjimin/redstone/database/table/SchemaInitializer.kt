package io.github.mrjimin.redstone.database.table

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.database.Transactions
import org.jetbrains.exposed.v1.core.Table as SqlTable
import org.jetbrains.exposed.v1.jdbc.SchemaUtils

/** Creates missing tables and columns. Existing columns are never changed or dropped. */
internal class SchemaInitializer(
    private val transactions: Transactions,
    private val tables: List<SqlTable>,
) {
    @PostConstruct
    fun update() {
        if (tables.isEmpty()) return
        val declared = tables.toTypedArray()
        transactions.executeBlocking { SchemaUtils.create(*declared) }
        transactions.executeBlocking {
            SchemaUtils.addMissingColumnsStatements(*declared, withLogs = false)
                .filter { it.contains(" ADD ", ignoreCase = true) }
                .forEach { exec(it) }
        }
    }
}
