package io.github.mrjimin.redstone.paper.screen

import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import net.kyori.adventure.title.Title
import org.bukkit.entity.Player
import java.time.Duration

/** Action bars, titles and boss bars. */
class Screens internal constructor(
    private val redstoneScope: CoroutineScope,
    private val bukkitDispatcher: BukkitDispatcher,
) {
    fun actionBar(player: Player, text: Component) = player.sendActionBar(text)

    /** The times are in ticks. */
    fun title(
        player: Player,
        title: Component,
        subtitle: Component = Component.empty(),
        fadeIn: Int = 10,
        stay: Int = 70,
        fadeOut: Int = 20,
    ) {
        fun ticks(value: Int) = Duration.ofMillis(value * 50L)
        val times = Title.Times.times(ticks(fadeIn), ticks(stay), ticks(fadeOut))
        player.showTitle(Title.title(title, subtitle, times))
    }

    /** A bar that empties and disappears after [seconds]. */
    fun bossBar(player: Player, text: Component, seconds: Int = 5, color: BossBar.Color = BossBar.Color.WHITE) {
        require(seconds > 0) { "seconds must be positive" }
        val bar = BossBar.bossBar(text, 1f, color, BossBar.Overlay.PROGRESS)
        player.showBossBar(bar)
        redstoneScope.launch(bukkitDispatcher.of(player)) {
            for (left in seconds - 1 downTo 0) {
                delay(1000)
                bar.progress(left.toFloat() / seconds)
            }
            player.hideBossBar(bar)
        }
    }
}
