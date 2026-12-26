package io.github.mrjimin.redstone.paper.screen

import io.papermc.paper.scoreboard.numbers.NumberFormat
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.scoreboard.Criteria
import org.bukkit.scoreboard.DisplaySlot
import org.bukkit.scoreboard.Objective
import org.bukkit.scoreboard.Scoreboard

/** [number] as in [ScoreboardPacketProvider]. */
internal data class SidebarRow(val text: Component, val number: Component?)

/** What draws the sidebar of one player. */
internal interface SidebarSurface {
    fun draw(title: Component, rows: List<SidebarRow>)

    fun remove()
}

/** Sends only what changed. */
internal class PacketSidebar(
    private val viewer: Player,
    private val packets: ScoreboardPacketProvider,
    private val name: String,
) : SidebarSurface {
    private var title: Component? = null
    private var shown = emptyList<Pair<SidebarRow, Int>>()

    override fun draw(title: Component, rows: List<SidebarRow>) {
        if (this.title == null) packets.createObjective(viewer, name, ObjectiveSlot.SIDEBAR, title)
        else if (this.title != title) packets.updateObjective(viewer, name, title)
        this.title = title

        val next = rows.mapIndexed { index, row -> row to rows.size - index }
        next.forEachIndexed { index, line ->
            if (shown.getOrNull(index) != line) {
                val (row, score) = line
                packets.setScore(viewer, name, "rs$index", score, row.text, row.number)
            }
        }
        for (index in next.size until shown.size) packets.resetScore(viewer, name, "rs$index")
        shown = next
    }

    override fun remove() {
        if (title != null) packets.removeObjective(viewer, name)
        title = null
        shown = emptyList()
    }
}

/** A scoreboard of Bukkit, for plugins without redstone-nms. */
internal class BukkitSidebar(private val plugin: JavaPlugin, private val viewer: Player) : SidebarSurface {
    private var board: Scoreboard? = null
    private var objective: Objective? = null
    private var size = 0

    override fun draw(title: Component, rows: List<SidebarRow>) {
        val board = board ?: plugin.server.scoreboardManager.newScoreboard.also {
            board = it
            objective = it.registerNewObjective("redstone", Criteria.DUMMY, title).apply {
                displaySlot = DisplaySlot.SIDEBAR
            }
            viewer.scoreboard = it
        }
        val objective = checkNotNull(objective)
        objective.displayName(title)
        rows.forEachIndexed { index, row ->
            val score = objective.getScore("line$index")
            score.score = rows.size - index
            score.customName(row.text)
            score.numberFormat(
                row.number?.let { if (it == Component.empty()) NumberFormat.blank() else NumberFormat.fixed(it) },
            )
        }
        for (index in rows.size until size) board.resetScores("line$index")
        size = rows.size
    }

    override fun remove() {
        if (board != null) viewer.scoreboard = plugin.server.scoreboardManager.mainScoreboard
        board = null
        objective = null
        size = 0
    }
}
