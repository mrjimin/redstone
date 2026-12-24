package io.github.mrjimin.redstone.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/** Runs transactions for work that spans several repositories. */
class Transactions(private val database: Database) {
    /** Runs on a background thread. */
    suspend fun <T> execute(block: JdbcTransaction.() -> T): T =
        withContext(Dispatchers.IO) { executeBlocking(block) }

    /** Blocks the caller. For startup, shutdown and already asynchronous threads. */
    fun <T> executeBlocking(block: JdbcTransaction.() -> T): T =
        transaction(database) { block() }
}
