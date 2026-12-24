package io.github.mrjimin.redstone.database.repository

import io.github.mrjimin.redstone.database.Transactions
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction

/** Base class of repositories. Queries work from @PostConstruct on. */
abstract class DatabaseRepository {
    internal lateinit var transactions: Transactions

    protected suspend fun <T> query(block: JdbcTransaction.() -> T): T = transactions.execute(block)

    protected fun <T> queryBlocking(block: JdbcTransaction.() -> T): T = transactions.executeBlocking(block)
}
