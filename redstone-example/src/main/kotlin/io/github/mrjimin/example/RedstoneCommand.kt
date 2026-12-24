package io.github.mrjimin.example

import io.github.mrjimin.redstone.paper.annotations.command.Command
import io.github.mrjimin.redstone.paper.annotations.command.Subcommand
import io.github.mrjimin.redstone.paper.annotations.command.TabComplete
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

@Command("redstone", "rs", "레드스톤")
class RedstoneCommand(
    private val homes: HomeService
) {

    @Subcommand("ping", "핑")
    fun ping(sender: CommandSender, @TabComplete("1", "3", "5") times: Int = 1) {
        repeat(times.coerceIn(1, 5)) { sender.sendMessage("pong!") }
    }

    @Subcommand("home", "집")
    fun home(player: Player, @TabComplete(from = "homeNames") name: String) {
        if (name in homes.names()) player.sendMessage("$name 선택")
        else player.sendMessage("없는 집이에요.")
    }

    @Subcommand("home add", "집 추가")
    fun addHome(player: Player, name: String) {
        player.sendMessage(if (homes.add(name)) "$name 추가" else "이미 있어요.")
    }

    private fun homeNames() = homes.names()
}