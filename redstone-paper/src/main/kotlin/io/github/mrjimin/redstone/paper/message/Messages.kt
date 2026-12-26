package io.github.mrjimin.redstone.paper.message

import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.paper.applicationClass
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.NamespacedKey
import org.bukkit.command.CommandSender
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.jar.JarFile

/**
 * Texts of `lang/<locale>.yml` with `{name}` and PlaceholderAPI `%placeholders%`, MiniMessage tags
 * and legacy color codes. Prefer a [io.github.mrjimin.redstone.paper.annotation.Lang] interface;
 * use this class when the key is only known at runtime.
 *
 * Keys missing from a file of the server come from the file inside the jar.
 */
class Messages internal constructor(
    private val plugin: JavaPlugin,
    private val properties: LangProperties,
) : Reloadable {
    @Volatile private var catalog = LangCatalog(emptyMap(), emptyMap())
    private val placeholderApi = PlaceholderApi(plugin.logger)
    private val missing = ConcurrentHashMap.newKeySet<String>()

    /** The placeholders of this plugin, by the name between the percent signs. */
    internal var local: ((Player?, String) -> String?)? = null

    init {
        reload()
    }

    override fun onReload() = reload()

    /** Reads the `lang` folder again. Nothing changes when a file is invalid. */
    fun reload() {
        val bundled = bundledFiles()
        bundled.keys.forEach { name ->
            if (!File(plugin.dataFolder, "lang/$name").exists()) plugin.saveResource("lang/$name", false)
        }

        // lang/ko_kr.yml and every file of lang/ko_kr/ are the texts of ko_kr.
        val files = HashMap<String, Map<String, String>>()
        bundled.forEach { (name, text) -> files.merge(locale(name), texts(text)) { old, new -> old + new } }
        val folder = File(plugin.dataFolder, "lang")
        folder.walk().maxDepth(2).filter { it.isFile && it.extension == "yml" }.sorted().forEach { file ->
            val yaml = YamlConfiguration().apply { load(file) }
            val name = locale(file.relativeTo(folder).invariantSeparatorsPath)
            files[name] = files[name].orEmpty() + flatten(yaml)
        }
        catalog = LangCatalog(files, BUILT_IN.associateWith { texts(builtIn(it)) })
        locales = files.keys.toSortedSet()
        missing.clear()
        catalog.missing().forEach { (locale, keys) ->
            val more = if (keys.size > SHOWN) " and ${keys.size - SHOWN} more" else ""
            plugin.logger.warning("lang/$locale.yml is missing: ${keys.take(SHOWN).joinToString()}$more")
        }
    }

    /** The text for [viewer]: their language and their PlaceholderAPI values. */
    fun get(viewer: CommandSender?, key: String, placeholders: Map<String, Any?>): Component =
        MiniMessage.miniMessage().deserialize(format(viewer, key, placeholders))

    fun get(viewer: CommandSender?, key: String, vararg placeholders: Pair<String, Any?>): Component =
        get(viewer, key, placeholders.toMap())

    /**
     * One component for each line of a YAML list, such as the lore of an item.
     * The lines are not italic unless the text says so.
     */
    fun lines(viewer: CommandSender?, key: String, placeholders: Map<String, Any?>): List<Component> {
        val (template, player) = find(viewer, key)
        return template.split('\n').map { line ->
            MiniMessage.miniMessage().deserialize(fill(line, placeholders, player))
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)
        }
    }

    fun lines(viewer: CommandSender?, key: String, vararg placeholders: Pair<String, Any?>): List<Component> =
        lines(viewer, key, placeholders.toMap())

    fun send(receiver: CommandSender, key: String, placeholders: Map<String, Any?>) =
        receiver.sendMessage(get(receiver, key, placeholders))

    fun send(receiver: CommandSender, key: String, vararg placeholders: Pair<String, Any?>) =
        send(receiver, key, placeholders.toMap())

    /** [text] is a key of the language files or the text itself. One component for each line, not italic. */
    internal fun text(viewer: CommandSender?, text: String, placeholders: Map<String, Any?>): List<Component> {
        if (has(text)) return lines(viewer, text, placeholders)
        return text.split('\n').map { line ->
            MiniMessage.miniMessage().deserialize(fill(line, placeholders, viewer as? Player))
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)
        }
    }

    /** Languages of the files of the plugin, such as `ko_kr`. */
    var locales: Set<String> = emptySet()
        private set

    private val localeKey by lazy { NamespacedKey(plugin, "locale") }

    /** The language [player] chose, over the one of their game. Null goes back to that one. It is saved. */
    fun setLocale(player: Player, locale: String?) {
        val data = player.persistentDataContainer
        if (locale == null) data.remove(localeKey)
        else data.set(localeKey, PersistentDataType.STRING, locale.lowercase())
    }

    /** The language [player] reads. */
    fun localeOf(player: Player): String =
        player.persistentDataContainer.get(localeKey, PersistentDataType.STRING)
            ?: player.takeIf { properties.useClientLocale }
                ?.locale()?.let { "${it.language}_${it.country}".lowercase() }
            ?: properties.default.lowercase()

    /** Sends [key] to every player and the console, each in their language. */
    fun broadcast(key: String, vararg placeholders: Pair<String, Any?>) {
        val values = placeholders.toMap()
        plugin.server.onlinePlayers.forEach { send(it, key, values) }
        send(plugin.server.consoleSender, key, values)
    }

    /** A title of an inventory: the text of [text] in the language of [viewer], in MiniMessage. */
    internal fun plain(viewer: CommandSender?, text: String, values: Map<String, Any?> = emptyMap()): String {
        val (template, player) = if (has(text)) find(viewer, text) else text to (viewer as? Player)
        return fill(template, values, player)
    }

    internal fun has(key: String) = catalog.find(key, properties.default, properties.default) != null

    /** A description of a command: the text of the key when [text] is one, otherwise [text] itself. */
    internal fun describe(viewer: CommandSender?, text: String): String =
        if (text.isEmpty() || !has(text)) text
        else PlainTextComponentSerializer.plainText().serialize(get(viewer, text, emptyMap()))

    private fun format(viewer: CommandSender?, key: String, placeholders: Map<String, Any?>): String {
        val (template, player) = find(viewer, key)
        return fill(template, placeholders, player)
    }

    /** The template in the language of [viewer], and the player for PlaceholderAPI. */
    private fun find(viewer: CommandSender?, key: String): Pair<String, Player?> {
        val player = viewer as? Player
        val locale = player?.let(::localeOf) ?: properties.default.lowercase()
        val template = catalog.find(key, locale, properties.default.lowercase()) ?: key.also {
            if (missing.add(key)) plugin.logger.warning("Missing message: $key (add it to lang/${properties.default}.yml)")
        }
        return template to player
    }

    private fun fill(template: String, placeholders: Map<String, Any?>, player: Player?) =
        formatText(template, placeholders) { placeholder(player, it) }

    /** The value of a token such as `%player%`: of this plugin, or else of PlaceholderAPI. */
    internal fun placeholder(player: Player?, token: String): String? =
        local?.invoke(player, token.removeSurrounding("%")) ?: placeholderApi.resolve(token, player)

    /** The YAML files in the `lang` folder of the plugin jar, by file name. */
    private fun bundledFiles(): Map<String, String> {
        val root = File(applicationClass(plugin.javaClass).protectionDomain.codeSource.location.toURI())
        if (root.isDirectory) {
            val folder = File(root, "lang")
            return folder.walk().maxDepth(2).filter { it.isFile && it.extension == "yml" }
                .associate { it.relativeTo(folder).invariantSeparatorsPath to it.readText() }
        }
        return JarFile(root).use { jar ->
            jar.entries().asSequence()
                .filter { BUNDLED.matches(it.name) }
                .associate { entry ->
                    entry.name.substringAfter('/') to jar.getInputStream(entry).use { it.readBytes().decodeToString() }
                }
        }
    }

    private fun builtIn(locale: String): String =
        checkNotNull(Messages::class.java.getResourceAsStream("/redstone-lang/$locale.yml")) { "Missing $locale" }
            .use { it.readBytes().decodeToString() }

    private fun texts(yaml: String) = flatten(YamlConfiguration().apply { loadFromString(yaml) })

    /** A list becomes several lines. */
    private fun flatten(yaml: YamlConfiguration): Map<String, String> =
        yaml.getKeys(true)
            .filterNot { yaml.isConfigurationSection(it) }
            .associateWith { key ->
                if (yaml.isList(key)) yaml.getStringList(key).joinToString("\n") else yaml.getString(key).orEmpty()
            }

    private fun locale(path: String) = path.substringBefore('/').removeSuffix(".yml").lowercase()

    private companion object {
        const val SHOWN = 10
        val BUNDLED = Regex("lang/([^/]+/)?[^/]+\\.yml")
        val BUILT_IN = listOf("en_us", "ko_kr")
    }
}
