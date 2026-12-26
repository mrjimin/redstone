package io.github.mrjimin.redstone.paper.screen

import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.papermc.paper.scoreboard.numbers.NumberFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.scoreboard.Criteria
import org.bukkit.scoreboard.DisplaySlot
import java.util.UUID

/** A sidebar of each player. Folia has no scoreboards of plugins. */
class Sidebars internal constructor(
    private val plugin: JavaPlugin,
    private val messages: Messages,
    private val redstoneScope: CoroutineScope,
    private val bukkitDispatcher: BukkitDispatcher,
) {
    private val shown = HashMap<UUID, Job>()

    /**
     * [title] and [lines] are lang keys or texts. [lines] is read again every [refreshSeconds].
     * At most 15 lines are shown.
     */
    fun show(player: Player, title: String, refreshSeconds: Int = 1, lines: (Player) -> List<String>) {
        check(!bukkitDispatcher.isFolia) { "Sidebars are not available on Folia" }
        require(refreshSeconds > 0) { "refreshSeconds must be positive" }
        hide(player)

        val board = plugin.server.scoreboardManager.newScoreboard
        val heading = messages.text(player, title, emptyMap()).first()
        val objective = board.registerNewObjective("redstone", Criteria.DUMMY, heading)
        objective.displaySlot = DisplaySlot.SIDEBAR
        objective.numberFormat(NumberFormat.blank())
        var size = 0

        fun draw() {
            val texts = lines(player).flatMap { messages.text(player, it, emptyMap()) }.take(MAX_LINES)
            texts.forEachIndexed { index, text ->
                val score = objective.getScore("line$index")
                score.score = texts.size - index
                score.customName(text)
            }
            for (index in texts.size until size) board.resetScores("line$index")
            size = texts.size
        }

        draw()
        player.scoreboard = board
        shown[player.uniqueId] = redstoneScope.launch(bukkitDispatcher) {
            while (true) {
                delay(refreshSeconds * 1000L)
                draw()
            }
        }
    }

    fun hide(player: Player) {
        val job = shown.remove(player.uniqueId) ?: return
        job.cancel()
        player.scoreboard = plugin.server.scoreboardManager.mainScoreboard
    }

    @Subscribe
    fun onQuit(event: PlayerQuitEvent) = hide(event.player)

    @PreDestroy
    fun hideAll() {
        plugin.server.onlinePlayers.forEach(::hide)
    }

    private companion object {
        const val MAX_LINES = 15
    }
}
