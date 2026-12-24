package io.github.mrjimin.example.command

import io.github.mrjimin.example.home.HomeService
import io.github.mrjimin.redstone.context.Reloader
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.annotation.Permission
import io.github.mrjimin.redstone.paper.annotation.Command
import io.github.mrjimin.redstone.paper.annotation.Execute
import io.github.mrjimin.redstone.paper.annotation.Cooldown
import io.github.mrjimin.redstone.paper.annotation.Name
import io.github.mrjimin.redstone.paper.annotation.Range
import io.github.mrjimin.redstone.paper.annotation.Suggest
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

@Command("redstone", "rs", "레드스톤", description = "Redstone example")
class HomeCommand(
    private val homes: HomeService,
    private val messages: Messages,
    private val reloader: Reloader,
) {

    @Execute("reload")
    @Permission("redstone.reload")
    fun reload(sender: CommandSender) {
        reloader.reload()
        sender.sendMessage("설정을 다시 불러왔어요.")
    }

    @Execute("ping", "핑")
    fun ping(sender: CommandSender, @Range(1, 5) @Suggest("1", "3", "5") times: Int = 1) {
        repeat(times) { sender.sendMessage("pong!") }
    }

    @Execute("home", "집")
    fun home(player: Player, @Suggest(from = "homeNames") name: String) {
        if (name !in homes.names(player.uniqueId)) return messages.send(player, "home.missing", "name" to name)
        player.sendMessage("$name 선택")
    }

    @Execute("home add", "집 추가", description = "집을 추가해요")
    @Cooldown(3)
    fun addHome(player: Player, @Name("이름") name: String) {
        if (!homes.add(player.uniqueId, name)) return messages.send(player, "home.full")
        messages.send(player, "home.added", "name" to name)
    }

    private fun homeNames(sender: CommandSender) =
        (sender as? Player)?.let { homes.names(it.uniqueId) }.orEmpty()
}
