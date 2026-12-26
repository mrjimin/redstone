package io.github.mrjimin.redstone.paper.screen

import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.data.bundledYaml
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.github.mrjimin.redstone.paper.script.ScriptContext
import io.github.mrjimin.redstone.paper.script.Scripts
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.kyori.adventure.text.Component
import org.bukkit.NamespacedKey
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Level

/**
 * The sidebar of each player: a board of `sidebars/<id>.yml`, or one that code shows. With redstone-nms it is
 * drawn with packets, which leaves the scoreboard of the player alone and works on Folia.
 */
class Sidebars internal constructor(
    private val plugin: JavaPlugin,
    private val messages: Messages,
    private val scripts: Scripts,
    private val packets: ScoreboardPackets,
    private val redstoneScope: CoroutineScope,
    private val bukkitDispatcher: BukkitDispatcher,
) : Reloadable {
    private class Code(val title: String, val ticks: Int, val lines: (Player) -> List<String>)

    private class Session(val player: Player) {
        var job: Job? = null
        var surface: SidebarSurface? = null
        var code: Code? = null
        var chosen: String? = null
    }

    private val sessions = ConcurrentHashMap<UUID, Session>()
    private var boards = emptyList<SidebarBoard>()
    private val hiddenKey by lazy { NamespacedKey(plugin, "sidebar_hidden") }

    /** The ids of the YAML boards. */
    val ids: Set<String> get() = boards.mapTo(LinkedHashSet()) { it.id }

    /**
     * Shows a sidebar from code, over the YAML boards, until [hide]. [title] and [lines] are lang keys or texts.
     * [lines] is read again every [refreshSeconds]. At most 15 lines are shown.
     */
    fun show(player: Player, title: String, refreshSeconds: Int = 1, lines: (Player) -> List<String>) {
        check(packets.provider != null || !bukkitDispatcher.isFolia) { "Sidebars need redstone-nms on Folia" }
        require(refreshSeconds > 0) { "refreshSeconds must be positive" }
        val session = session(player)
        session.code = Code(title, refreshSeconds * 20, lines)
        start(session)
    }

    /** Shows the board [id] whatever its requirement says. Null chooses by priority and requirement again. */
    fun choose(player: Player, id: String?) {
        require(id == null || id in ids) { "Unknown sidebar: $id" }
        val session = session(player)
        session.code = null
        session.chosen = id
        start(session)
    }

    /** Takes back [show] and [choose]. A board with `auto` comes back. */
    fun hide(player: Player) = choose(player, null)

    fun isVisible(player: Player): Boolean =
        player.persistentDataContainer.get(hiddenKey, PersistentDataType.BOOLEAN) != true

    /** Turns every sidebar of the player on or off. It is saved. */
    fun setVisible(player: Player, visible: Boolean) {
        val data = player.persistentDataContainer
        if (visible) data.remove(hiddenKey) else data.set(hiddenKey, PersistentDataType.BOOLEAN, true)
        start(session(player))
    }

    /** True when the sidebar is now on. */
    fun toggle(player: Player): Boolean {
        val visible = !isVisible(player)
        setVisible(player, visible)
        return visible
    }

    /** The `toggle_command` names of the boards. */
    internal fun commands(): Set<String> = boards.flatMapTo(LinkedHashSet()) { it.commands }

    /** A wrong board is left out with a warning. */
    internal fun load() {
        val folder = File(plugin.dataFolder, "sidebars")
        if (!folder.exists()) bundledYaml(plugin, "sidebars").forEach { plugin.saveResource(it, false) }

        boards = folder.listFiles { file -> file.extension == "yml" }.orEmpty().sortedBy { it.name }.mapNotNull { file ->
            runCatching {
                val yaml = YamlConfiguration().apply { load(file) }
                SidebarBoard.read(file.nameWithoutExtension, yaml, scripts::requirements)
            }.onFailure { plugin.logger.warning("sidebars/${file.name}: ${it.message}") }.getOrNull()
        }.sortedByDescending { it.priority }
        plugin.server.onlinePlayers.forEach { start(session(it)) }
    }

    override fun onReload() = load()

    @Subscribe
    fun onJoin(event: PlayerJoinEvent) {
        if (boards.isNotEmpty()) start(session(event.player))
    }

    @Subscribe
    fun onQuit(event: PlayerQuitEvent) {
        sessions.remove(event.player.uniqueId)?.job?.cancel()
    }

    @PreDestroy
    fun hideAll() {
        sessions.values.forEach {
            it.job?.cancel()
            it.surface?.remove()
        }
        sessions.clear()
    }

    private fun session(player: Player): Session = sessions.computeIfAbsent(player.uniqueId) { Session(player) }

    private fun start(session: Session) {
        session.job?.cancel()
        val dispatcher = bukkitDispatcher.of(session.player)
        session.job = redstoneScope.launch(dispatcher, start = CoroutineStart.UNDISPATCHED) {
            try {
                run(session)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                plugin.logger.log(Level.SEVERE, "The sidebar of ${session.player.name} failed", e)
            }
        }
    }

    /** Draws until there is nothing to show. */
    private suspend fun run(session: Session) {
        val player = session.player
        var tick = 0L
        var selectAt = 0L
        var board: SidebarBoard? = null
        while (isVisible(player)) {
            val code = session.code
            val next: Long
            if (code != null) {
                surface(session)?.draw(text(player, code.title), rows(player, code.lines(player)))
                next = tick + code.ticks
            } else {
                if (boards.isEmpty()) break
                if (tick >= selectAt) {
                    board = select(player, session.chosen)
                    selectAt = tick + SELECT_TICKS
                }
                val current = board
                if (current == null) {
                    session.surface?.remove()
                    next = selectAt
                } else {
                    surface(session)?.draw(text(player, current.title.at(tick)), rows(player, current, tick))
                    next = minOf(selectAt, nextDraw(tick, current.update, current.texts))
                }
            }
            delay((next - tick) * MILLIS_PER_TICK)
            tick = next
        }
        session.surface?.remove()
    }

    private fun select(player: Player, chosen: String?): SidebarBoard? =
        boards.firstOrNull { it.id == chosen }
            ?: boards.firstOrNull { board ->
                board.auto && ScriptContext(player).let { context -> board.requirements.all { it.test(context) } }
            }

    private fun surface(session: Session): SidebarSurface? =
        session.surface ?: run {
            val provider = packets.provider
            when {
                provider != null ->
                    PacketSidebar(session.player, provider, "rs_${plugin.name.lowercase()}_side")
                bukkitDispatcher.isFolia -> null
                else -> BukkitSidebar(plugin, session.player)
            }.also { session.surface = it }
        }

    private fun values(player: Player) = mapOf("player" to player.name)

    private fun text(player: Player, text: String): Component =
        messages.text(player, text, values(player)).firstOrNull() ?: Component.empty()

    private fun rows(player: Player, lines: List<String>): List<SidebarRow> =
        lines.flatMap { messages.text(player, it, values(player)) }
            .take(MAX_LINES)
            .map { SidebarRow(it, Component.empty()) }

    private fun rows(player: Player, board: SidebarBoard, tick: Long): List<SidebarRow> =
        board.lines.flatMap { line ->
            val right = line.right?.let { text(player, it.at(tick)) } ?: Component.empty().takeUnless { board.numbers }
            messages.text(player, line.text.at(tick), values(player)).map { SidebarRow(it, right) }
        }.take(MAX_LINES)

    private companion object {
        const val MAX_LINES = 15
        const val MILLIS_PER_TICK = 50L
        const val SELECT_TICKS = 20L
    }
}
