package io.github.mrjimin.redstone.paper.screen

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player

/** Where the client shows an objective. */
enum class ObjectiveSlot { SIDEBAR, LIST }

/** A team that only one client knows. [color] is a name of NamedTextColor. */
data class NameTeam(
    val name: String,
    val entry: String,
    val prefix: Component,
    val suffix: Component,
    val color: String?,
)

/**
 * Scoreboard packets, which change nothing on the server. A `number` is what is written at the right of a
 * score: null shows the score itself and an empty component shows nothing.
 */
interface ScoreboardPacketProvider {
    fun createObjective(viewer: Player, name: String, slot: ObjectiveSlot, title: Component)

    fun updateObjective(viewer: Player, name: String, title: Component)

    fun removeObjective(viewer: Player, name: String)

    fun setScore(viewer: Player, objective: String, owner: String, score: Int, display: Component?, number: Component?)

    fun resetScore(viewer: Player, objective: String, owner: String)

    fun createTeam(viewer: Player, team: NameTeam)

    fun updateTeam(viewer: Player, team: NameTeam)

    fun removeTeam(viewer: Player, name: String)
}

/** redstone-nms sets the [provider]. */
class ScoreboardPackets {
    var provider: ScoreboardPacketProvider? = null
}
