package io.github.mrjimin.redstone.exposed.player

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.paper.annotation.Scheduled
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.kyori.adventure.text.Component
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerPreLoginEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin
import java.util.UUID
import java.util.logging.Level

class PlayerDataListener(
    private val repositories: List<PlayerDataRepository<*>>,
    @Qualifier("redstoneScope") private val scope: CoroutineScope,
    private val plugin: JavaPlugin,
) : Listener {
    @PostConstruct
    fun loadOnlinePlayers() {
        plugin.server.onlinePlayers.forEach { player ->
            repositories.forEach { it.join(player.uniqueId) }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    fun onPreLogin(event: AsyncPlayerPreLoginEvent) {
        if (event.loginResult != AsyncPlayerPreLoginEvent.Result.ALLOWED) return
        try {
            repositories.forEach { it.open(event.uniqueId) }
        } catch (e: Exception) {
            plugin.logger.log(Level.SEVERE, "Failed to load data of ${event.uniqueId}", e)
            event.disallow(
                AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                Component.text("Failed to load your data. Please try again."),
            )
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onJoin(event: PlayerJoinEvent) {
        repositories.forEach { it.join(event.player.uniqueId) }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onQuit(event: PlayerQuitEvent) {
        val uuid = event.player.uniqueId
        repositories.forEach { repository ->
            repository.quit(uuid)
            scope.launch(Dispatchers.IO) {
                runCatching { repository.flush(uuid) }.onFailure { report(uuid, it) }
            }
        }
    }

    @Scheduled(fixedDelay = 300, initialDelay = 300)
    suspend fun autoSave() {
        withContext(Dispatchers.IO) { flushAll() }
    }

    @PreDestroy
    fun flushAll() {
        repositories.forEach { it.flushAll(::report) }
    }

    private fun report(uuid: UUID, error: Throwable) {
        plugin.logger.log(Level.SEVERE, "Failed to save data of $uuid", error)
    }
}
