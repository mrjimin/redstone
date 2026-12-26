package io.github.mrjimin.redstone.database.shared

import org.jetbrains.exposed.v1.core.Table

/** A running cooldown. Each plugin has its own. */
internal object CooldownRows : Table("redstone_cooldowns") {
    val plugin = varchar("plugin", 64)
    val owner = varchar("owner", 64)
    val cooldown = varchar("cooldown_key", 191)
    val endsAt = long("ends_at")

    override val primaryKey = PrimaryKey(plugin, owner, cooldown)
}
