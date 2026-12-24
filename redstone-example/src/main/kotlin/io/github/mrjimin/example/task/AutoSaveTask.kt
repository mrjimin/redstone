package io.github.mrjimin.example.task

import io.github.mrjimin.example.home.HomeRepository
import io.github.mrjimin.redstone.annotation.Component
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.github.mrjimin.redstone.paper.annotation.Scheduled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.bukkit.plugin.java.JavaPlugin

@Component
class AutoSaveTask(
    private val repository: HomeRepository,
    private val plugin: JavaPlugin,
    private val main: BukkitDispatcher,
) {
    @Scheduled(fixedDelay = 300, initialDelay = 300)
    suspend fun save() {
        withContext(Dispatchers.IO) { repository.save() }
        withContext(main) { plugin.logger.info("Homes saved.") }
    }
}
