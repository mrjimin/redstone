package io.github.mrjimin.example.extra

import io.github.mrjimin.redstone.paper.annotation.Command
import io.github.mrjimin.redstone.paper.annotation.Confirm
import io.github.mrjimin.redstone.paper.annotation.Execute
import io.github.mrjimin.redstone.paper.economy.Economy
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.prompt.Prompts
import io.github.mrjimin.redstone.paper.screen.Sidebars
import io.github.mrjimin.redstone.paper.text.toMMComponent
import org.bukkit.entity.Player
import java.time.Duration

@Command("extra")
class ExtraCommand(
    private val prompts: Prompts,
    private val sidebars: Sidebars,
    private val economy: Economy,
    private val messages: Messages,
) {
    @Execute("reset")
    @Confirm
    fun reset(player: Player) {
        player.sendMessage("&a초기화했어요.".toMMComponent())
    }

    @Execute("name")
    suspend fun name(player: Player) {
        val name = prompts.ask(player, "&e새 이름을 채팅에 입력하세요. (취소: cancel)") ?: return
        if (prompts.confirm(player, "&8$name 으로 할까요?")) {
            player.sendMessage("&a이름: &f$name".toMMComponent())
        }
    }

    @Execute("time")
    fun time(player: Player, duration: Duration) {
        player.sendMessage("&e${duration.seconds}초".toMMComponent())
    }

    @Execute("money")
    fun money(player: Player) {
        val text = if (economy.isAvailable) economy.format(economy.balance(player)) else "경제 플러그인이 없어요"
        player.sendMessage("&6$text".toMMComponent())
    }

    @Execute("board")
    fun board(player: Player) =
        sidebars.show(player, "&6Redstone") { listOf("&7이름: &f${it.name}", "&7체력: &f${it.health.toInt()}") }

    @Execute("language")
    fun language(player: Player, locale: String) = messages.setLocale(player, locale)
}
