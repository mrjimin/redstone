package io.github.mrjimin.redstone.paper.tab

import io.github.mrjimin.redstone.paper.screen.NameTeam
import io.github.mrjimin.redstone.paper.screen.ObjectiveSlot
import io.github.mrjimin.redstone.paper.screen.ScoreboardPacketProvider
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player

/** What the others see of one player. */
internal data class TabEntry(val name: String, val team: NameTeam?, val number: Component?)

/** The name tags and numbers that one client was sent. Only changes are sent again. */
internal class TabView(
    private val viewer: Player,
    private val packets: ScoreboardPacketProvider,
    private val objective: String,
) {
    private val teams = HashMap<String, NameTeam>()
    private val numbers = HashMap<String, Component>()
    private var created = false

    fun sync(entries: Collection<TabEntry>) {
        val wanted = entries.mapNotNull { it.team }.associateBy { it.name }
        // Removals first: a player joins a new team after leaving the old one.
        (teams.keys - wanted.keys).forEach {
            packets.removeTeam(viewer, it)
            teams.remove(it)
        }
        wanted.forEach { (name, team) ->
            val old = teams.put(name, team)
            if (old == null) packets.createTeam(viewer, team)
            else if (old != team) packets.updateTeam(viewer, team)
        }

        val scores = entries.mapNotNull { entry -> entry.number?.let { entry.name to it } }.toMap()
        if (scores.isEmpty()) return removeObjective()
        if (!created) {
            packets.createObjective(viewer, objective, ObjectiveSlot.LIST, Component.empty())
            created = true
        }
        (numbers.keys - scores.keys).forEach {
            packets.resetScore(viewer, objective, it)
            numbers.remove(it)
        }
        scores.forEach { (owner, number) ->
            if (numbers.put(owner, number) != number) packets.setScore(viewer, objective, owner, 0, null, number)
        }
    }

    fun remove() {
        teams.keys.forEach { packets.removeTeam(viewer, it) }
        teams.clear()
        removeObjective()
    }

    private fun removeObjective() {
        if (created) packets.removeObjective(viewer, objective)
        created = false
        numbers.clear()
    }
}
