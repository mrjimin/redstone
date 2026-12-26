package io.github.mrjimin.redstone.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import java.io.File

internal fun createDataSource(properties: DatabaseProperties, folder: File, poolName: String): HikariDataSource {
    val config = HikariConfig()
    config.poolName = poolName
    config.connectionTimeout = properties.connectionTimeout * 1000
    properties.properties.forEach(config::addDataSourceProperty)

    when (properties.type) {
        DatabaseType.SQLITE -> {
            folder.mkdirs()
            config.driverClassName = "org.sqlite.JDBC"
            config.jdbcUrl = "jdbc:sqlite:${File(folder, properties.file).absolutePath}"
            config.maximumPoolSize = 1
        }

        DatabaseType.MYSQL -> config.server(properties, "mysql", "com.mysql.cj.jdbc.Driver")
        DatabaseType.MARIADB -> config.server(properties, "mariadb", "org.mariadb.jdbc.Driver")
        DatabaseType.POSTGRESQL -> config.server(properties, "postgresql", "org.postgresql.Driver")
    }
    return HikariDataSource(config)
}

private fun HikariConfig.server(properties: DatabaseProperties, scheme: String, driver: String) {
    driverClassName = driver
    val port = if (properties.port == 0) properties.type.defaultPort else properties.port
    jdbcUrl = "jdbc:$scheme://${properties.host}:$port/${properties.database}"
    username = properties.username.ifEmpty { properties.type.defaultUsername }
    password = properties.password
    maximumPoolSize = properties.poolSize
    minimumIdle = properties.minimumIdle
    maxLifetime = properties.maxLifetime * 1000
}
