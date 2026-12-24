package io.github.mrjimin.example

import io.github.mrjimin.redstone.paper.annotations.command.Command
import io.github.mrjimin.redstone.paper.annotations.command.Greedy
import io.github.mrjimin.redstone.paper.annotations.command.Name
import io.github.mrjimin.redstone.paper.annotations.command.Subcommand
import io.github.mrjimin.redstone.paper.annotations.command.TabComplete
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

@Command("redstone", "rs", "레드스톤")
class RedstoneCommand {

    @Subcommand("ping", "핑")
    fun ping(sender: CommandSender, @Name("횟수") times: Int = 1) {
        repeat(times.coerceIn(1, 5)) { sender.sendMessage("pong!") }
    }

    @Subcommand("home", "집")
    fun home(player: Player, @Name("이름") @TabComplete("homes") name: String) {
        player.sendMessage("$name 선택")
    }

    private fun homes(sender: CommandSender) = listOf("기지", "농장")
}