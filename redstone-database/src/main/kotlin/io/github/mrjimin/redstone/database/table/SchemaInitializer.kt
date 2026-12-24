package io.github.mrjimin.redstone.database.table

import io.github.mrjimin.redstone.RedstoneException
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
                .forEach { statement ->
                    try {
                        exec(statement)
                    } catch (e: Exception) {
                        throw RedstoneException(
                            "The database table no longer matches the code, and Redstone only adds columns. " +
                                "Back up the data, then rename or drop the old table (for SQLite, move the database file). " +
                                "Failed statement: $statement",
                            e,
                        )
                    }
                }
        }
    }
}
