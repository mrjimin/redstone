package io.github.mrjimin.example

import io.github.mrjimin.redstone.annotation.Component
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.github.mrjimin.redstone.paper.scheduler.annotation.Scheduled
import kotlinx.coroutines.withContext
import net.kyori.adventure.text.Component as PaperComponent
import org.bukkit.Bukkit

@Component
class AutoTask(
    private val homes: HomeService,
    private val main: BukkitDispatcher,
) {
    @Scheduled(every = 10, delay = 5)
    suspend fun report() {
        withContext(main) {
            Bukkit.broadcast(PaperComponent.text("집 목록: ${homes.names().joinToString()}"))
        }
    }
}