package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.paper.data.bundledYaml
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.item.ItemYaml
import io.github.mrjimin.redstone.paper.item.RedstoneItem
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.github.mrjimin.redstone.paper.script.ScriptContext
import io.github.mrjimin.redstone.paper.script.Scripts
import io.github.mrjimin.redstone.paper.stats.Stats
import io.github.mrjimin.redstone.paper.stats.formatNumber
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.MemoryConfiguration
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.logging.Level

/** The menus of `menus/<id>.yml`. */
class Menus internal constructor(
    private val plugin: JavaPlugin,
    private val messages: Messages,
    private val items: ItemRegistry,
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

    /** False when the `open_requirement` of the menu is not met. */
    fun open(player: Player, id: String): Boolean {
        val menu = requireNotNull(menus[id]) { "Unknown menu: $id" }
        val script = menu.definition.open
        val context = ScriptContext(player)
        val allowed = script == null || script.allows(context)
        if (allowed) menu.open(player)
        // The next tick: the menu is open by then, and this can be a click in another one.
        script?.let { support.later(player) { launch(player) { scripts.run(it, "menu:$id:open", context) } } }
        return allowed
    }

    /** The `open_command` names and the menus they open. */
    internal fun commands(): Map<String, String> =
        menus.values.flatMap { menu -> menu.definition.commands.map { it to menu.definition.id } }.toMap()

    internal fun title(viewer: Player, text: String, values: Map<String, String>): String =
        messages.plain(viewer, text, values)

    internal fun entries(viewer: Player, source: PageSource): List<Map<String, String>> = when (source) {
        is PageSource.Leaderboard -> stats.board.ranking(source.stat, source.period).map {
            mapOf("rank" to it.position.toString(), "name" to it.name, "value" to formatNumber(it.value))
        }
        PageSource.Players -> plugin.server.onlinePlayers
            .filter { viewer.canSee(it) }
            .map { it.name }
            .sorted()
            .map { mapOf("name" to it) }
        PageSource.Items -> items.ids.sorted().map { mapOf("id" to it) }
        is PageSource.Entries -> source.entries
    }

    /** The item of an entry for [values], or null when it cannot be made. */
    internal fun icon(entry: MenuEntry, values: Map<String, String>): RedstoneItem? {
        entry.item?.let { return it }
        return runCatching {
            val reference = entry.reference
                ?: values["id"].takeIf { entry.source == PageSource.Items && !entry.section.contains("material") }
            if (reference == null) return ItemYaml.read(entry.section, values)
            items[values.entries.fold(reference) { text, (key, value) -> text.replace("%$key%", value) }]
        }.onFailure { plugin.logger.warning("Menu item ${entry.name}: ${it.message}") }.getOrNull()
    }

    internal fun click(menu: YamlMenu, view: MenuView, entry: MenuEntry, click: ClickType, values: Map<String, String>) {
        val side = when {
            click.isLeftClick -> "left_click"
            click.isRightClick -> "right_click"
            else -> return
        }
        val kind = listOfNotNull("shift_$side".takeIf { click.isShiftClick }, side, "click")
            .firstOrNull { it in entry.scripts } ?: return
        val player = view.player
        // The next tick: the script can open and close inventories.
        support.later(player) {
            launch(player) {
                scripts.run(
                    entry.scripts.getValue(kind),
                    "menu:${menu.definition.id}:${entry.name}:$kind",
                    ScriptContext(player, values = values),
                )
                if (view.isViewing) view.redraw()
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
        if (!folder.exists()) bundledYaml(plugin, "menus").forEach { plugin.saveResource(it, false) }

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
        val packet = yaml.getBoolean("packet")
        val type = parseMenuType(
            yaml.getString("inventory_type"),
            if (yaml.contains("size")) yaml.getInt("size") else null,
            packet,
        )
        // A packet menu can also draw on the 36 slots of the player.
        val slotCount = if (packet) type.size + 36 else type.size
        val titles = if (yaml.isList("menu_title")) yaml.getStringList("menu_title")
        else listOf(yaml.getString("menu_title") ?: id)
        require(titles.isNotEmpty()) { "menu_title is empty" }
        val entries = yaml.getConfigurationSection("items")?.let { section ->
            section.getKeys(false).map { name ->
                try {
                    entry(name, requireNotNull(section.getConfigurationSection(name)) { "not a section" }, slotCount)
                } catch (e: IllegalArgumentException) {
                    throw IllegalArgumentException("$name: ${e.message}", e)
                }
            }
        }.orEmpty()
        val commands = if (yaml.isList("open_command")) yaml.getStringList("open_command")
        else listOfNotNull(yaml.getString("open_command"))
        commands.forEach { require(COMMAND.matches(it)) { "'$it' cannot be a command" } }

        return MenuDefinition(
            id,
            titles,
            yaml.getInt("title_interval", 10),
            yaml.getInt("update_interval"),
            packet,
            type,
            commands,
            scripts.script(yaml.get("open_commands"), yaml.get("open_requirement")),
            yaml.getConfigurationSection("fill_item")?.let { section ->
                check(section, ItemYaml.KEYS)
                ItemYaml.read(section).also(items.renderer::check)
            },
            entries,
        )
    }

    private fun entry(name: String, section: ConfigurationSection, size: Int): MenuEntry {
        check(section, ItemYaml.KEYS + ENTRY_KEYS)
        val typeName = section.getString("type") ?: "ITEM"
        val type = requireNotNull(EntryType.entries.find { it.name.equals(typeName, ignoreCase = true) }) {
            "unknown type: $typeName. Use ${EntryType.entries.joinToString()}"
        }
        val slot = requireNotNull(section.get("slot") ?: section.get("slots")) { "slot is missing" }
        val slots = parseSlots(if (slot is List<*>) slot.joinToString(",") else slot.toString(), size)

        val source = if (type == EntryType.PAGE) {
            val written = requireNotNull(section.getString("source")) { "a PAGE needs a source" }
            parseSource(written, section.getMapList("entries"))
        } else {
            null
        }
        val reference = section.getString("item")
        var item: RedstoneItem? = null
        val frames = frames(section)
        require(frames.isEmpty() || (type != EntryType.PAGE && reference == null)) {
            "frames only work for an item written in the menu"
        }
        if (frames.isNotEmpty()) {
            item = frames.first()
        } else if (type != EntryType.PAGE) {
            if (reference == null) item = ItemYaml.read(section).also(items.renderer::check)
            else require(items[reference] != null) { "unknown item: $reference" }
        } else if (reference == null && source != PageSource.Items) {
            require(section.contains("material")) { "material is missing" }
        }

        val scripted = CLICKS.mapNotNull { kind ->
            scripts.script(section.get("${kind}_commands"), section.get("${kind}_requirement"), section.get("cooldown"))
                ?.let { kind to it }
        }.toMap()
        return MenuEntry(
            name,
            type,
            slots,
            section.getInt("priority"),
            item,
            reference,
            section,
            source,
            scripts.requirements(section.get("view_requirement")),
            frames,
            section.getInt("interval", 10),
            scripted,
        )
    }

    /** Each frame changes some keys of the item of the entry. */
    private fun frames(section: ConfigurationSection): List<RedstoneItem> =
        section.getMapList("frames").map { frame ->
            val merged = MemoryConfiguration()
            val written = ItemYaml.KEYS.filter(section::contains).associateWith { section.get(it) }
            (written + frame.mapKeys { it.key.toString() }).forEach { (key, value) ->
                when (value) {
                    is Map<*, *> -> merged.createSection(key, value)
                    is ConfigurationSection -> merged.createSection(key, value.getValues(false))
                    else -> merged.set(key, value)
                }
            }
            check(merged, ItemYaml.KEYS)
            ItemYaml.read(merged).also(items.renderer::check)
        }

    private fun check(section: ConfigurationSection, keys: Set<String>) {
        val unknown = section.getKeys(false) - keys
        require(unknown.isEmpty()) { "unknown keys: ${unknown.joinToString()}" }
    }

    private companion object {
        val MENU_KEYS = setOf(
            "menu_title", "open_command", "inventory_type", "size", "open_commands", "open_requirement", "fill_item",
            "items", "packet", "update_interval", "title_interval",
        )
        val CLICKS = listOf("click", "left_click", "right_click", "shift_left_click", "shift_right_click")
        val ENTRY_KEYS = setOf(
            "type", "slot", "slots", "priority", "item", "source", "entries", "view_requirement", "cooldown",
            "frames", "interval",
        ) + CLICKS.flatMap { listOf("${it}_commands", "${it}_requirement") }
        val COMMAND = Regex("[a-z0-9_-]+")
    }
}
