package io.github.mrjimin.redstone.exposed

import io.github.mrjimin.redstone.annotation.ConfigurationProperties

@ConfigurationProperties(file = "database.yml")
data class DatabaseProperties(
    val type: DatabaseType = DatabaseType.SQLITE,
    val file: String = "data.db",
    val host: String = "localhost",
    val port: Int = 3306,
    val database: String = "minecraft",
    val username: String = "root",
    val password: String = "",
    val poolSize: Int = 10,
)
