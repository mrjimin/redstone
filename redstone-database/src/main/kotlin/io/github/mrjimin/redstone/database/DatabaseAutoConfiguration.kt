package io.github.mrjimin.redstone.database

import com.zaxxer.hikari.HikariDataSource
import io.github.mrjimin.redstone.annotation.AutoConfiguration
import io.github.mrjimin.redstone.annotation.Bean
import io.github.mrjimin.redstone.annotation.ConditionalOnClass
import io.github.mrjimin.redstone.annotation.ConditionalOnMissingBean
import io.github.mrjimin.redstone.annotation.Import
import io.github.mrjimin.redstone.database.DatabaseProperties
import io.github.mrjimin.redstone.database.createDataSource
import io.github.mrjimin.redstone.database.player.PlayerDataListener
import io.github.mrjimin.redstone.database.player.PlayerDataRepository
import io.github.mrjimin.redstone.database.player.PlayerLocks
import io.github.mrjimin.redstone.database.player.PlayerSessions
import io.github.mrjimin.redstone.database.repository.RepositoryInjector
import io.github.mrjimin.redstone.database.table.SchemaInitializer
import io.github.mrjimin.redstone.database.Transactions
import javax.sql.DataSource
import org.bukkit.plugin.java.JavaPlugin
import org.jetbrains.exposed.v1.core.Table as SqlTable
import org.jetbrains.exposed.v1.jdbc.Database

/** Turns on when Exposed and HikariCP are on the classpath. Your own DataSource or Database bean wins. */
@AutoConfiguration
@ConditionalOnClass("org.jetbrains.exposed.v1.jdbc.Database", "com.zaxxer.hikari.HikariDataSource")
@Import(DatabaseProperties::class, PlayerDataListener::class)
internal class DatabaseAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(DataSource::class)
    fun dataSource(properties: DatabaseProperties, plugin: JavaPlugin): HikariDataSource =
        createDataSource(properties, plugin.dataFolder, "${plugin.name}-pool")

    @Bean
    @ConditionalOnMissingBean(Database::class)
    fun database(dataSource: DataSource): Database = Database.connect(dataSource)

    @Bean
    fun transactions(database: Database): Transactions = Transactions(database)

    @Bean
    fun schemaInitializer(transactions: Transactions, tables: List<SqlTable>): SchemaInitializer =
        SchemaInitializer(transactions, tables + PlayerLocks)

    @Bean
    fun repositoryInjector(transactions: Transactions, schema: SchemaInitializer): RepositoryInjector =
        RepositoryInjector(transactions)

    @Bean
    fun playerSessions(
        transactions: Transactions,
        repositories: List<PlayerDataRepository<*>>,
        properties: DatabaseProperties,
        plugin: JavaPlugin,
    ): PlayerSessions = PlayerSessions(transactions, repositories, properties, plugin.name)
}
