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
    }
    return HikariDataSource(config)
}

private fun HikariConfig.server(properties: DatabaseProperties, scheme: String, driver: String) {
    driverClassName = driver
    jdbcUrl = "jdbc:$scheme://${properties.host}:${properties.port}/${properties.database}"
    username = properties.username
    password = properties.password
    maximumPoolSize = properties.poolSize
    minimumIdle = properties.minimumIdle
    maxLifetime = properties.maxLifetime * 1000
}
