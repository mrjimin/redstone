package io.github.mrjimin.redstone.nms.v26_3.scoreboard

import io.github.mrjimin.redstone.nms.v26_3.player.send
import io.github.mrjimin.redstone.paper.screen.NameTeam
import io.github.mrjimin.redstone.paper.screen.ObjectiveSlot
import io.github.mrjimin.redstone.paper.screen.ScoreboardPacketProvider
import io.papermc.paper.adventure.PaperAdventure
import net.kyori.adventure.text.Component
import net.minecraft.network.chat.numbers.BlankFormat
import net.minecraft.network.chat.numbers.FixedFormat
import net.minecraft.network.chat.numbers.NumberFormat
import net.minecraft.network.protocol.game.*
import net.minecraft.world.scores.DisplaySlot
import net.minecraft.world.scores.Objective
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Scoreboard
import net.minecraft.world.scores.TeamColor
import net.minecraft.world.scores.criteria.ObjectiveCriteria
import org.bukkit.entity.Player
import java.util.Optional

/** The objectives and teams here only carry data into packets: the server never has them. */
internal class Scoreboards : ScoreboardPacketProvider {
    private val board = Scoreboard()

    override fun createObjective(viewer: Player, name: String, slot: ObjectiveSlot, title: Component) {
        val objective = objective(name, title)
        viewer.send(ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_ADD))
        val display = when (slot) {
            ObjectiveSlot.SIDEBAR -> DisplaySlot.SIDEBAR
            ObjectiveSlot.LIST -> DisplaySlot.LIST
        }
        viewer.send(ClientboundSetDisplayObjectivePacket(display, objective))
    }

    override fun updateObjective(viewer: Player, name: String, title: Component) =
        viewer.send(ClientboundSetObjectivePacket(objective(name, title), ClientboundSetObjectivePacket.METHOD_CHANGE))

    override fun removeObjective(viewer: Player, name: String) = viewer.send(
        ClientboundSetObjectivePacket(objective(name, Component.empty()), ClientboundSetObjectivePacket.METHOD_REMOVE),
    )

    override fun setScore(
        viewer: Player,
        objective: String,
        owner: String,
        score: Int,
        display: Component?,
        number: Component?,
    ) {
        val format: NumberFormat? = number?.let {
            if (it == Component.empty()) BlankFormat.INSTANCE else FixedFormat(PaperAdventure.asVanilla(it))
        }
        viewer.send(
            ClientboundSetScorePacket(
                owner,
                objective,
                score,
                Optional.ofNullable(display?.let { PaperAdventure.asVanilla(it) }),
                Optional.ofNullable(format),
            ),
        )
    }

    override fun resetScore(viewer: Player, objective: String, owner: String) =
        viewer.send(ClientboundResetScorePacket(owner, objective))

    override fun createTeam(viewer: Player, team: NameTeam) =
        viewer.send(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team(team), true))

    override fun updateTeam(viewer: Player, team: NameTeam) =
        viewer.send(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team(team), false))

    override fun removeTeam(viewer: Player, name: String) =
        viewer.send(ClientboundSetPlayerTeamPacket.createRemovePacket(PlayerTeam(board, name)))

    private fun objective(name: String, title: Component) = Objective(
        board,
        name,
        ObjectiveCriteria.DUMMY,
        PaperAdventure.asVanilla(title),
        ObjectiveCriteria.RenderType.INTEGER,
        false,
        null,
    )

    private fun team(team: NameTeam) = PlayerTeam(board, team.name).apply {
        setPlayerPrefix(PaperAdventure.asVanilla(team.prefix))
        setPlayerSuffix(PaperAdventure.asVanilla(team.suffix))
        team.color?.let { setColor(Optional.of(TeamColor.valueOf(it.uppercase()))) }
        players.add(team.entry)
    }
}
