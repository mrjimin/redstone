package io.github.mrjimin.redstone.database.shared

import io.github.mrjimin.redstone.database.Transactions
import io.github.mrjimin.redstone.paper.cooldown.CooldownChange
import io.github.mrjimin.redstone.paper.cooldown.SharedCooldowns
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

internal class DatabaseCooldowns(
    private val transactions: Transactions,
    private val pluginName: String,
    private val clock: () -> Long = System::currentTimeMillis,
) : SharedCooldowns {
    override fun save(changes: List<CooldownChange>) {
        transactions.executeBlocking { changes.forEach(::write) }
    }

    override fun load(owners: List<String>?): List<CooldownChange> = transactions.executeBlocking {
        CooldownRows.selectAll()
            .where {
                val running = (CooldownRows.plugin eq pluginName) and (CooldownRows.endsAt greater clock())
                if (owners == null) running else running and (CooldownRows.owner inList owners)
            }
            .map { CooldownChange(it[CooldownRows.owner], it[CooldownRows.cooldown], it[CooldownRows.endsAt]) }
    }

    /** Removes the cooldowns that ran out. */
    fun clean() {
        transactions.executeBlocking {
            CooldownRows.deleteWhere { (plugin eq pluginName) and (endsAt less clock()) }
        }
    }

    private fun write(change: CooldownChange) {
        fun key() = (CooldownRows.plugin eq pluginName) and (CooldownRows.owner eq change.owner) and
            (CooldownRows.cooldown eq change.key)

        if (change.until == 0L) {
            CooldownRows.deleteWhere { key() }
            return
        }
        fun extend(): Boolean = CooldownRows.update({ key() }) { it[CooldownRows.endsAt] = change.until } > 0

        if (extend()) return
        val inserted = CooldownRows.insertIgnore {
            it[plugin] = pluginName
            it[owner] = change.owner
            it[cooldown] = change.key
            it[endsAt] = change.until
        }.insertedCount > 0
        if (!inserted) extend()
    }
}
