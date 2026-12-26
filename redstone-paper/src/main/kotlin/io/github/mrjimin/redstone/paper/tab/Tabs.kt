package io.github.mrjimin.redstone.paper.tab

import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.github.mrjimin.redstone.paper.screen.NameTeam
import io.github.mrjimin.redstone.paper.screen.ScoreboardPackets
import io.github.mrjimin.redstone.paper.screen.nextDraw
import io.github.mrjimin.redstone.paper.script.ScriptContext
import io.github.mrjimin.redstone.paper.script.Scripts
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Level

/**
 * The player list of `tab.yml`: header and footer, names with a prefix and suffix in the order of their groups,
 * and with redstone-nms name tags above heads and a number beside each name.
 */
class Tabs internal constructor(
    private val plugin: JavaPlugin,
    private val messages: Messages,
    private val scripts: Scripts,
    private val packets: ScoreboardPackets,
    private val redstoneScope: CoroutineScope,
    private val bukkitDispatcher: BukkitDispatcher,
) : Reloadable {
    private class Session(val player: Player) {
        var job: Job? = null
        var view: TabView? = null
        var group: String? = null
        var name: Component? = null
        var order = 0
        var around: Pair<Component, Component>? = null
    }

    private val sessions = ConcurrentHashMap<UUID, Session>()
    private val entries = ConcurrentHashMap<UUID, TabEntry>()
    private var layout: TabLayout? = null

    /** The group of `tab.yml` that [player] is in, or null. */
    fun group(player: Player): String? = sessions[player.uniqueId]?.group

    /** Draws the list of [player] now, such as after their rank changed. */
    fun update(player: Player) {
        if (layout != null) start(sessions.computeIfAbsent(player.uniqueId) { Session(player) })
    }

    internal fun load() {
        val file = File(plugin.dataFolder, "tab.yml")
        if (!file.exists() && plugin.getResource("tab.yml") != null) plugin.saveResource("tab.yml", false)
        layout = if (!file.exists()) {
            null
        } else {
            runCatching {
                TabLayout.read(YamlConfiguration().apply { load(file) }, scripts::requirements)
            }.onFailure { plugin.logger.warning("tab.yml: ${it.message}") }.getOrNull()
        }
        layout?.let {
            if (packets.provider == null && (it.nametag || it.number != null)) {
                plugin.logger.warning("tab.yml: 'nametag' and 'number' need redstone-nms")
            }
        }
        plugin.server.onlinePlayers.forEach(::update)
    }

    override fun onReload() {
        clear()
        load()
    }

    @Subscribe
    fun onJoin(event: PlayerJoinEvent) = update(event.player)

    @Subscribe
    fun onQuit(event: PlayerQuitEvent) {
        sessions.remove(event.player.uniqueId)?.job?.cancel()
        entries.remove(event.player.uniqueId)
    }

    /** Gives every player the list of the server back. */
    @PreDestroy
    fun clear() {
        sessions.values.forEach { session ->
            session.job?.cancel()
            session.view?.remove()
            if (session.name != null) {
                session.player.playerListName(null)
                session.player.playerListOrder = 0
            }
            if (session.around != null) {
                session.player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty())
            }
        }
        sessions.clear()
        entries.clear()
    }

    private fun start(session: Session) {
        session.job?.cancel()
        val dispatcher = bukkitDispatcher.of(session.player)
        session.job = redstoneScope.launch(dispatcher, start = CoroutineStart.UNDISPATCHED) {
            var tick = 0L
            try {
                while (true) {
                    val layout = layout ?: break
                    draw(session, layout, tick)
                    val next = nextDraw(tick, layout.update, layout.texts)
                    delay((next - tick) * MILLIS_PER_TICK)
                    tick = next
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                plugin.logger.log(Level.SEVERE, "The player list of ${session.player.name} failed", e)
            }
        }
    }

    /** The name of the player of [session] for everyone, then what this player sees. */
    private fun draw(session: Session, layout: TabLayout, tick: Long) {
        val player = session.player
        val context = ScriptContext(player)
        val index = layout.groups.indexOfFirst { group -> group.requirements.all { it.test(context) } }
        val group = layout.groups.getOrNull(index)
        session.group = group?.id

        val prefix = group?.let { text(player, it.prefix.at(tick)) } ?: Component.empty()
        val suffix = group?.let { text(player, it.suffix.at(tick)) } ?: Component.empty()
        if (layout.groups.isNotEmpty()) {
            val color = group?.color?.let(NamedTextColor.NAMES::value)
            val name = Component.empty().append(prefix).append(Component.text(player.name, color)).append(suffix)
            if (name != session.name) {
                player.playerListName(name)
                session.name = name
            }
            val order = if (layout.sort && group != null) layout.groups.size - index else 0
            if (order != session.order) {
                player.playerListOrder = order
                session.order = order
            }
        }
        entries[player.uniqueId] = TabEntry(
            player.name,
            if (layout.nametag && group != null) {
                NameTeam("rs%03d_%s".format(index, player.name), player.name, prefix, suffix, group.color)
            } else {
                null
            },
            layout.number?.let { text(player, it.at(tick)) },
        )

        if (layout.header.isNotEmpty() || layout.footer.isNotEmpty()) {
            val around = lines(player, layout.header.map { it.at(tick) }) to
                lines(player, layout.footer.map { it.at(tick) })
            if (around != session.around) {
                player.sendPlayerListHeaderAndFooter(around.first, around.second)
                session.around = around
            }
        }

        val provider = packets.provider ?: return
        val view = session.view
            ?: TabView(player, provider, "rs_${plugin.name.lowercase()}_list").also { session.view = it }
        view.sync(entries.values)
    }

    private fun values(player: Player) = mapOf("player" to player.name)

    private fun text(player: Player, text: String): Component =
        messages.text(player, text, values(player)).firstOrNull() ?: Component.empty()

    private fun lines(player: Player, texts: List<String>): Component {
        val lines = texts.flatMap { messages.text(player, it, values(player)) }
        return lines.foldIndexed(Component.empty()) { index, all: Component, line ->
            (if (index == 0) all else all.append(Component.newline())).append(line)
        }
    }

    private companion object {
        const val MILLIS_PER_TICK = 50L
    }
}
