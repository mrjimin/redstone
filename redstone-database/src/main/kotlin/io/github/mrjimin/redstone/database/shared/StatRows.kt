package io.github.mrjimin.redstone.database.shared

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.java.javaUUID

/** One value of a player in one period. Each plugin has its own. */
internal object StatRows : Table("redstone_stats") {
    val plugin = varchar("plugin", 64)
    val stat = varchar("stat", 64)
    val span = varchar("span", 8)
    val player = javaUUID("player")
    val name = varchar("name", 32).nullable()
    val stamp = varchar("stamp", 16)
    val amount = double("amount")

    override val primaryKey = PrimaryKey(plugin, stat, span, player)
}
