package io.github.mrjimin.redstone.paper.screen

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import java.lang.reflect.Proxy

/** A player that is only passed through. */
internal val viewer = Proxy.newProxyInstance(Player::class.java.classLoader, arrayOf(Player::class.java)) { _, _, _ ->
    null
} as Player

/** Writes down what would be sent. */
internal class FakePackets : ScoreboardPacketProvider {
    val sent = mutableListOf<String>()

    fun take(): List<String> = sent.toList().also { sent.clear() }

    override fun createObjective(viewer: Player, name: String, slot: ObjectiveSlot, title: Component) {
        sent += "create $name $slot"
    }

    override fun updateObjective(viewer: Player, name: String, title: Component) {
        sent += "title $name"
    }

    override fun removeObjective(viewer: Player, name: String) {
        sent += "remove $name"
    }

    override fun setScore(
        viewer: Player,
        objective: String,
        owner: String,
        score: Int,
        display: Component?,
        number: Component?,
    ) {
        sent += "score $owner $score"
    }

    override fun resetScore(viewer: Player, objective: String, owner: String) {
        sent += "reset $owner"
    }

    override fun createTeam(viewer: Player, team: NameTeam) {
        sent += "team ${team.name}"
    }

    override fun updateTeam(viewer: Player, team: NameTeam) {
        sent += "change ${team.name}"
    }

    override fun removeTeam(viewer: Player, name: String) {
        sent += "leave $name"
    }
}
