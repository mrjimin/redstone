package io.github.mrjimin.redstone.paper.prompt

import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.item.item
import io.github.mrjimin.redstone.paper.menu.Menu
import io.github.mrjimin.redstone.paper.menu.MenuSupport
import io.github.mrjimin.redstone.paper.menu.MenuView
import io.github.mrjimin.redstone.paper.message.Messages
import io.papermc.paper.event.player.AsyncChatEvent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Asks a player and waits for the answer. Call these from suspend functions on the main thread. */
class Prompts internal constructor(
    private val messages: Messages,
    private val menus: MenuSupport,
) {
    private val waiting = ConcurrentHashMap<UUID, CompletableDeferred<String?>>()

    /**
     * The next chat message of [player], which nobody else sees. Null when they type `cancel` or `취소`,
     * leave, do not answer in [seconds] or are asked again.
     *
     * @param question a lang key or a text, sent before waiting
     */
    suspend fun ask(player: Player, question: String, seconds: Int = 60): String? {
        val answer = CompletableDeferred<String?>()
        waiting.put(player.uniqueId, answer)?.complete(null)
        messages.text(player, question, mapOf("player" to player.name)).forEach(player::sendMessage)
        try {
            return withTimeoutOrNull(seconds * 1000L) { answer.await() }
        } finally {
            waiting.remove(player.uniqueId, answer)
        }
    }

    /** Opens a yes or no menu. Closing it means no. */
    suspend fun confirm(player: Player, title: String): Boolean {
        val answer = CompletableDeferred<Boolean>()
        ConfirmMenu(messages.plain(player, title), answer).also { it.support = menus }.open(player)
        return answer.await()
    }

    @Subscribe(priority = EventPriority.LOWEST)
    fun onChat(event: AsyncChatEvent) {
        val answer = waiting.remove(event.player.uniqueId) ?: return
        event.isCancelled = true
        val text = PlainTextComponentSerializer.plainText().serialize(event.message()).trim()
        answer.complete(text.takeUnless { it.equals("cancel", ignoreCase = true) || it == "취소" })
    }

    @Subscribe
    fun onQuit(event: PlayerQuitEvent) {
        waiting.remove(event.player.uniqueId)?.complete(null)
    }

    private class ConfirmMenu(title: String, private val answer: CompletableDeferred<Boolean>) : Menu(title, rows = 3) {
        override fun draw(view: MenuView) {
            view.button(11, item(Material.LIME_WOOL) { name("redstone.menu.yes") }) { choose(view, true) }
            view.button(15, item(Material.RED_WOOL) { name("redstone.menu.no") }) { choose(view, false) }
        }

        private fun choose(view: MenuView, value: Boolean) {
            answer.complete(value)
            view.close()
        }

        override fun onClose(view: MenuView) {
            answer.complete(false)
        }
    }
}
