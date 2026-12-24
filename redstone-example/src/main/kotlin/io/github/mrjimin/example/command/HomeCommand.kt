package io.github.mrjimin.example.command

import io.github.mrjimin.example.home.HomeService
import io.github.mrjimin.redstone.paper.command.CommandException
import io.github.mrjimin.redstone.paper.annotation.CommandController
import io.github.mrjimin.redstone.paper.annotation.CommandMapping
import io.github.mrjimin.redstone.paper.annotation.Cooldown
import io.github.mrjimin.redstone.paper.annotation.Range
import io.github.mrjimin.redstone.paper.annotation.Suggest
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

@CommandController("redstone", "rs", "레드스톤", description = "Redstone example")
class HomeCommand(private val homes: HomeService) {

    @CommandMapping("ping", "핑")
    fun ping(sender: CommandSender, @Range(1, 5) @Suggest("1", "3", "5") times: Int = 1) {
        repeat(times) { sender.sendMessage("pong!") }
    }

    @CommandMapping("home", "집")
    fun home(player: Player, @Suggest(from = "homeNames") name: String) {
        if (name !in homes.names(player.uniqueId)) throw CommandException("없는 집이에요.")
        player.sendMessage("$name 선택")
    }

    @CommandMapping("home add", "집 추가")
    @Cooldown(3)
    fun addHome(player: Player, name: String) {
        if (!homes.add(player.uniqueId, name)) throw CommandException("이미 있거나 더 만들 수 없어요.")
        player.sendMessage("$name 추가")
    }

    private fun homeNames(sender: CommandSender) =
        (sender as? Player)?.let { homes.names(it.uniqueId) }.orEmpty()
}
