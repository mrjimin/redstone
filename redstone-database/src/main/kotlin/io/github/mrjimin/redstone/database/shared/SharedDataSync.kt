package io.github.mrjimin.redstone.database.shared

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.database.DatabaseProperties
import io.github.mrjimin.redstone.database.Transactions
import io.github.mrjimin.redstone.database.table.SchemaInitializer
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.cooldown.Cooldowns
import io.github.mrjimin.redstone.paper.stats.Stats
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import org.bukkit.event.player.AsyncPlayerPreLoginEvent
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

/** Moves [Stats] and [Cooldowns] into the database, and keeps them the same on every server. */
internal class SharedDataSync(
    private val plugin: JavaPlugin,
    private val properties: DatabaseProperties,
    private val stats: Stats,
    private val cooldowns: Cooldowns,
    private val transactions: Transactions,
    // Asked for so that the tables exist first.
    @Suppress("unused") private val schema: SchemaInitializer,
    @Qualifier("redstoneScope") private val scope: CoroutineScope,
) {
    private val changed = Channel<Unit>(Channel.CONFLATED)
    private var jobs = emptyList<Job>()

    @PostConstruct
    fun start() {
        require(properties.syncInterval > 0) { "redstone.database.sync-interval must be positive" }
        val storage = DatabaseCooldowns(transactions, plugin.name)
        stats.share(DatabaseStats(transactions, plugin.name))
        cooldowns.share(storage) { changed.trySend(Unit) }

        jobs = listOf(
            // A cooldown is written at once, as the player may switch servers right away.
            scope.launch(Dispatchers.IO) { for (signal in changed) attempt("cooldowns", cooldowns::flush) },
            scope.launch(Dispatchers.IO) {
                while (isActive) {
                    delay(properties.syncInterval * 1000)
                    attempt("statistics", stats::sync)
                    attempt("cooldowns") {
                        cooldowns.refresh()
                        storage.clean()
                    }
                }
            },
        )
    }

    @Subscribe
    fun onPreLogin(event: AsyncPlayerPreLoginEvent) {
        // Commands count by name, items and scripts by id.
        attempt("cooldowns") { cooldowns.refresh(listOf(event.uniqueId.toString(), event.name)) }
    }

    @PreDestroy
    fun stop() {
        jobs.forEach { it.cancel() }
        attempt("statistics", stats::sync)
        attempt("cooldowns", cooldowns::flush)
    }

    private fun attempt(what: String, action: () -> Unit) {
        try {
            action()
        } catch (e: Exception) {
            plugin.logger.log(Level.WARNING, "Could not sync the $what with the database", e)
        }
    }
}
