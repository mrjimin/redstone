package io.github.mrjimin.redstone.database.player

import io.github.mrjimin.redstone.database.table.PlayerTable
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert
import java.util.UUID

/** A [PlayerDataRepository] stored as one row of [table]. Only the mapping has to be written. */
abstract class PlayerRepository<T : Any>(private val table: PlayerTable) : PlayerDataRepository<T>() {
    protected abstract fun read(row: ResultRow): T

    /** Sets every column except the primary key. */
    protected abstract fun write(row: UpdateBuilder<*>, data: T)

    final override fun JdbcTransaction.load(uuid: UUID): T? =
        table.selectAll().where { table.id eq uuid }.singleOrNull()?.let(::read)

    final override fun JdbcTransaction.save(uuid: UUID, data: T) {
        table.upsert {
            it[table.id] = uuid
            write(it, data)
        }
    }
}
