package io.github.mrjimin.redstone.database.player

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.java.javaUUID

/** Which server may write the data of a player. Each plugin has its own locks. */
internal object PlayerLocks : Table("redstone_player_locks") {
    val player = javaUUID("player")
    val plugin = varchar("plugin", 64)
    val server = varchar("server", 36)
    val expiresAt = long("expires_at")

    override val primaryKey = PrimaryKey(player, plugin)
}
