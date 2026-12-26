package io.github.mrjimin.redstone.database

import io.github.mrjimin.redstone.annotation.ConfigurationProperties

/** `redstone.database` in application.yml. */
@ConfigurationProperties(prefix = "redstone.database", file = "application.yml")
data class DatabaseProperties(
    val type: DatabaseType = DatabaseType.SQLITE,
    val file: String = "data.db",
    val host: String = "localhost",
    /** 0 is the usual port of the [type]. */
    val port: Int = 0,
    val database: String = "minecraft",
    /** Empty is the usual user of the [type]. */
    val username: String = "",
    val password: String = "",
    val poolSize: Int = 10,
    val minimumIdle: Int = poolSize,
    /** Seconds to wait for a connection. */
    val connectionTimeout: Long = 30,
    /** Seconds after which a connection is replaced. */
    val maxLifetime: Long = 1800,
    /** Options of the JDBC driver. */
    val properties: Map<String, String> = emptyMap(),
    /** Seconds between automatic saves of player data. */
    val saveInterval: Long = 300,
    /** How long a player stays locked after a server stops responding. */
    val lockSeconds: Long = 30,
    /** Seconds between reading the statistics and cooldowns of other servers. */
    val syncInterval: Long = 30,
)
