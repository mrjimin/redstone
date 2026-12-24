package io.github.mrjimin.redstone.database.player

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.database.DatabaseProperties
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.player.AsyncPlayerPreLoginEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin
import java.util.UUID
import java.util.logging.Level

internal class PlayerDataListener(
    private val sessions: PlayerSessions,
    private val properties: DatabaseProperties,
    private val plugin: JavaPlugin,
    private val main: BukkitDispatcher,
    @Qualifier("redstoneScope") private val scope: CoroutineScope,
) {
    @PostConstruct
    fun start() {
        require(properties.saveInterval > 0) { "redstone.database.save-interval must be positive" }
        require(properties.lockSeconds >= 5) { "redstone.database.lock-seconds must be at least 5" }
        if (!sessions.enabled) return

        repeatEvery(properties.saveInterval * 1000) { sessions.saveAll(::report) }
        repeatEvery(properties.lockSeconds * 1000 / 3) {
            sessions.closeAbandoned(::report)
            sessions.heartbeat()
        }
        plugin.server.onlinePlayers.forEach { player ->
            sessions.open(player.uniqueId)
            if (!sessions.join(player.uniqueId)) waitFor(player)
        }
    }

    // The login is never delayed: a proxy keeps the player on the old server until this one accepts.
    @Subscribe(priority = EventPriority.HIGHEST)
    fun onPreLogin(event: AsyncPlayerPreLoginEvent) {
        if (!sessions.enabled || event.loginResult != AsyncPlayerPreLoginEvent.Result.ALLOWED) return
        try {
            sessions.open(event.uniqueId)
        } catch (e: Exception) {
            report(event.uniqueId, e)
            event.disallow(
                AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                Component.text("Failed to load your data. Please try again."),
            )
        }
    }

    @Subscribe(priority = EventPriority.LOWEST)
    fun onJoin(event: PlayerJoinEvent) {
        if (!sessions.enabled) return
        if (!sessions.join(event.player.uniqueId)) waitFor(event.player)
    }

    /** Runs after the join handlers of LOWEST, so that the data is visible to them. */
    @Subscribe(priority = EventPriority.LOW)
    fun announce(event: PlayerJoinEvent) {
        if (sessions.isLoaded(event.player.uniqueId)) loaded(event.player)
    }

    @Subscribe(priority = EventPriority.MONITOR)
    fun onQuit(event: PlayerQuitEvent) {
        val uuid = event.player.uniqueId
        sessions.quit(uuid)
        scope.launch(Dispatchers.IO) {
            runCatching { sessions.close(uuid) }.onFailure { report(uuid, it) }
        }
    }

    @PreDestroy
    fun stop() {
        sessions.shutdown(::report)
    }

    private fun waitFor(player: Player) {
        val uuid = player.uniqueId
        scope.launch(Dispatchers.IO) {
            while (sessions.isWaiting(uuid)) {
                delay(RETRY_MILLIS)
                val ready = runCatching { sessions.retry(uuid) }.onFailure { report(uuid, it) }.getOrDefault(false)
                if (ready) withContext(main) { plugin.server.getPlayer(uuid)?.let(::loaded) }
            }
        }
    }

    private fun loaded(player: Player) {
        plugin.server.pluginManager.callEvent(PlayerDataLoadedEvent(player))
    }

    private fun repeatEvery(millis: Long, task: () -> Unit) {
        scope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(millis)
                runCatching(task).onFailure { plugin.logger.log(Level.SEVERE, "Failed to keep player data", it) }
            }
        }
    }

    private fun report(uuid: UUID, error: Throwable) {
        plugin.logger.log(Level.SEVERE, "Failed to load or save data of $uuid", error)
    }

    private companion object {
        const val RETRY_MILLIS = 250L
    }
}
