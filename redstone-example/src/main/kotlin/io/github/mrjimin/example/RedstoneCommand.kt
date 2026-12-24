package io.github.mrjimin.example

import io.github.mrjimin.redstone.paper.command.CommandException
import io.github.mrjimin.redstone.paper.command.annotation.*
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

@Command("redstone", "rs", "레드스톤")
class RedstoneCommand(
    private val homes: HomeService
) {

    @Mapping("ping", "핑")
    fun ping(sender: CommandSender, @Range(1, 5) @Suggest("1", "3", "5") times: Int = 1) {
        repeat(times) { sender.sendMessage("pong!") }
    }

    @Mapping("home", "집")
    fun home(player: Player, @Suggest(from = "homeNames") name: String) {
        if (name !in homes.names()) throw CommandException("없는 집이에요.")
        player.sendMessage("$name 선택")
    }

    @Mapping("home add", "집 추가")
    @Cooldown(3)
    fun addHome(player: Player, name: String) {
        if (!homes.add(name)) throw CommandException("이미 있어요.")
        player.sendMessage("$name 추가")
    }

    private fun homeNames() = homes.names()
}