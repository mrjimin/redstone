package io.github.mrjimin.redstone.exposed

import com.zaxxer.hikari.HikariDataSource
import io.github.mrjimin.redstone.annotation.Bean
import io.github.mrjimin.redstone.annotation.Configuration
import org.bukkit.plugin.java.JavaPlugin
import org.jetbrains.exposed.v1.jdbc.Database

@Configuration
internal class DatabaseConfiguration {
    @Bean
    fun dataSource(properties: DatabaseProperties, plugin: JavaPlugin): HikariDataSource =
        createDataSource(properties, plugin.dataFolder, "${plugin.name}-pool")

    @Bean
    fun database(dataSource: HikariDataSource): Database = Database.connect(dataSource)
}
