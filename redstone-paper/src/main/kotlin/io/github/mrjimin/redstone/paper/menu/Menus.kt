package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.paper.applicationClass
import io.github.mrjimin.redstone.paper.economy.Economy
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.item.ItemYaml
import io.github.mrjimin.redstone.paper.item.RedstoneItem
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.github.mrjimin.redstone.paper.script.ScriptContext
import io.github.mrjimin.redstone.paper.script.Scripts
import io.github.mrjimin.redstone.paper.stats.Stats
import io.github.mrjimin.redstone.paper.stats.resolve
import io.github.mrjimin.redstone.paper.text.toMMComponent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import net.kyori.adventure.text.Component
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.jar.JarFile
import java.util.logging.Level

/** The menus of `menus/<id>.yml`. */
class Menus internal constructor(
    private val plugin: JavaPlugin,
    private val messages: Messages,
    internal val items: ItemRegistry,
    private val economy: Economy,
    private val stats: Stats,
    private val scripts: Scripts,
    private val support: MenuSupport,
    @Qualifier("redstoneScope") private val scope: CoroutineScope,
    private val bukkitDispatcher: BukkitDispatcher,
) : Reloadable {
    private var menus = emptyMap<String, YamlMenu>()

    val ids: Set<String> get() = menus.keys

    init {
        scripts.menus = this
    }

    /** False when the player may not open the menu. */
    fun open(player: Player, id: String): Boolean {
        val menu = requireNotNull(menus[id]) { "Unknown menu: $id" }
        val definition = menu.definition
        if (definition.permission != null && !player.hasPermission(definition.permission)) {
            messages.send(player, "redstone.command.no-permission")
            return false
        }
        menu.open(player)
        definition.open?.let { script ->
            support.later(player) { launch(player) { scripts.run(script, "menu:$id:open", ScriptContext(player)) } }
        }
        return true
    }

    /** Menus that have a `command`, by the name of the command. */
    internal fun commands(): Map<String, String> =
        menus.values.mapNotNull { menu -> menu.definition.command?.let { it to menu.definition.id } }.toMap()

    internal fun permission(id: String): String? = menus[id]?.definition?.permission

    internal fun title(viewer: Player, text: String): Component = messages.plain(viewer, text).toMMComponent()

    /** Fills `{player}`, `{money}`, `{value_…}`, `{rank_…}` and `{top_…}` of the texts of [item]. */
    internal fun values(viewer: Player, item: RedstoneItem): Array<Pair<String, Any?>> {
        val texts = (listOfNotNull(item.name) + item.lore).joinToString("\n") { messages.plain(viewer, it) }
        return TOKEN.findAll(texts).map { it.groupValues[1] }.distinct().mapNotNull { key ->
            val value = when (key) {
                "player" -> viewer.name
                "money" -> if (economy.isAvailable) economy.format(economy.balance(viewer)) else "-"
                else -> stats.board.resolve(key, viewer.uniqueId)
            }
            value?.let { key to it }
        }.toList().toTypedArray()
    }

    internal fun click(menu: YamlMenu, view: MenuView, entry: MenuEntry, click: ClickType) {
        val script = when {
            click.isLeftClick -> entry.leftClick ?: entry.click
            click.isRightClick -> entry.rightClick ?: entry.click
            else -> null
        } ?: return
        val player = view.player
        // The next tick: the script can open and close inventories.
        support.later(player) {
            launch(player) {
                scripts.run(script, "menu:${menu.definition.id}:${entry.name}", ScriptContext(player))
                if (player.openInventory.topInventory.holder === view) view.redraw()
            }
        }
    }

    private fun launch(player: Player, block: suspend () -> Unit) {
        scope.launch(bukkitDispatcher.of(player), start = CoroutineStart.UNDISPATCHED) {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                plugin.logger.log(Level.SEVERE, "A menu action of ${player.name} failed", e)
            }
        }
    }

    override fun onReload() {
        support.closeAll()
        load()
    }

    /** A wrong menu is left out with a warning. */
    internal fun load() {
        val folder = File(plugin.dataFolder, "menus")
        if (!folder.exists()) bundled().forEach { plugin.saveResource(it, false) }

        menus = folder.listFiles { file -> file.extension == "yml" }.orEmpty().sortedBy { it.name }.mapNotNull { file ->
            val id = file.nameWithoutExtension
            runCatching {
                val yaml = YamlConfiguration().apply { load(file) }
                YamlMenu(definition(id, yaml), this).also { it.support = support }
            }.onFailure { plugin.logger.warning("menus/${file.name}: ${it.message}") }.getOrNull()?.let { id to it }
        }.toMap()
    }

    private fun definition(id: String, yaml: ConfigurationSection): MenuDefinition {
        check(yaml, MENU_KEYS)
        val rows = if (yaml.contains("rows")) yaml.getInt("rows") else 3
        require(rows in 1..6) { "rows must be between 1 and 6" }
        val entries = yaml.getConfigurationSection("items")?.let { section ->
            section.getKeys(false).map { name ->
                try {
                    entry(name, requireNotNull(section.getConfigurationSection(name)) { "not a section" }, rows * 9)
                } catch (e: IllegalArgumentException) {
                    throw IllegalArgumentException("$name: ${e.message}", e)
                }
            }
        }.orEmpty()

        return MenuDefinition(
            id,
            yaml.getString("title") ?: id,
            rows,
            yaml.getString("permission"),
            yaml.getString("command")?.also { require(COMMAND.matches(it)) { "'$it' cannot be a command" } },
            yaml.get("open")?.let(scripts::actions),
            yaml.getConfigurationSection("fill")?.let { inline(it, emptySet()) },
            entries,
        )
    }

    private fun entry(name: String, section: ConfigurationSection, size: Int): MenuEntry {
        val slot = requireNotNull(section.get("slot") ?: section.get("slots")) { "slot is missing" }
        val slots = if (slot is List<*>) slot.joinToString(",") else slot.toString()
        val reference = section.getString("item")
        val item = if (reference == null) {
            inline(section, ENTRY_KEYS)
        } else {
            check(section, ENTRY_KEYS + "item")
            require(items[reference] != null) { "unknown item: $reference" }
            null
        }
        fun script(key: String) = section.get(key)?.let { scripts.parse(it) }
        return MenuEntry(
            name,
            parseSlots(slots, size),
            item,
            reference,
            scripts.requirements(section.get("show")),
            script("click"),
            script("left-click"),
            script("right-click"),
        )
    }

    private fun inline(section: ConfigurationSection, extra: Set<String>): RedstoneItem {
        check(section, ItemYaml.KEYS + extra)
        return ItemYaml.read(section).also(items.renderer::check)
    }

    private fun check(section: ConfigurationSection, keys: Set<String>) {
        val unknown = section.getKeys(false) - keys
        require(unknown.isEmpty()) { "unknown keys: ${unknown.joinToString()}" }
    }

    /** The menus inside the jar. */
    private fun bundled(): List<String> {
        val root = File(applicationClass(plugin.javaClass).protectionDomain.codeSource.location.toURI())
        if (root.isDirectory) {
            return File(root, "menus").listFiles { file -> file.extension == "yml" }.orEmpty().map { "menus/${it.name}" }
        }
        return JarFile(root).use { jar ->
            jar.entries().asSequence().map { it.name }.filter { BUNDLED.matches(it) }.toList()
        }
    }

    private companion object {
        val MENU_KEYS = setOf("title", "rows", "permission", "command", "open", "fill", "items")
        val ENTRY_KEYS = setOf("slot", "slots", "show", "click", "left-click", "right-click")
        val TOKEN = Regex("\\{(player|money|(?:value|rank|top)_[a-z0-9_-]+)}")
        val COMMAND = Regex("[a-z0-9_-]+")
        val BUNDLED = Regex("menus/[^/]+\\.yml")
    }
}
