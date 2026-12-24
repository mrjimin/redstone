package io.github.mrjimin.redstone.database

import io.github.mrjimin.redstone.annotation.ConfigurationProperties

/** `redstone.database` in application.yml. */
@ConfigurationProperties(prefix = "redstone.database")
data class DatabaseProperties(
    val type: DatabaseType = DatabaseType.SQLITE,
    val file: String = "data.db",
    val host: String = "localhost",
    val port: Int = 3306,
    val database: String = "minecraft",
    val username: String = "root",
    val password: String = "",
    val poolSize: Int = 10,
    /** Seconds between automatic saves of player data. */
    val saveInterval: Long = 300,
    /** How long a player stays locked after a server stops responding. */
    val lockSeconds: Long = 30,
)
