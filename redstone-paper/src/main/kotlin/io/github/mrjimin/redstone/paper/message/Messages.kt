package io.github.mrjimin.redstone.paper.message

import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.paper.text.legacyToMiniMessage
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.command.CommandSender
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Texts of `messages.yml` with `{name}` placeholders, MiniMessage tags and legacy color codes.
 *
 * Keys missing from the file of the server fall back to the file inside the jar.
 */
class Messages internal constructor(private val plugin: JavaPlugin) : Reloadable {
    @Volatile private var file = YamlConfiguration()
    private val defaults: YamlConfiguration? by lazy {
        plugin.getResource(FILE)?.reader()?.use(YamlConfiguration::loadConfiguration)
    }
    private val missing = ConcurrentHashMap.newKeySet<String>()

    init {
        reload()
    }

    override fun onReload() = reload()

    /** Reads `messages.yml` again. */
    fun reload() {
        val target = File(plugin.dataFolder, FILE)
        if (!target.exists() && plugin.getResource(FILE) != null) plugin.saveResource(FILE, false)
        file = YamlConfiguration().apply { if (target.exists()) load(target) }
        missing.clear()
    }

    /** Placeholder values are shown as they are, so player input cannot add tags or colors. */
    fun get(key: String, placeholders: Map<String, Any>): Component =
        MiniMessage.miniMessage().deserialize(format(key, placeholders))

    fun get(key: String, vararg placeholders: Pair<String, Any>): Component = get(key, placeholders.toMap())

    fun send(receiver: CommandSender, key: String, placeholders: Map<String, Any>) =
        receiver.sendMessage(get(key, placeholders))

    fun send(receiver: CommandSender, key: String, vararg placeholders: Pair<String, Any>) =
        send(receiver, key, placeholders.toMap())

    internal fun format(key: String, placeholders: Map<String, Any>): String {
        val template = file.getString(key) ?: defaults?.getString(key) ?: key.also {
            if (missing.add(key)) plugin.logger.warning("Missing message: $key")
        }
        return PLACEHOLDER.replace(legacyToMiniMessage(template)) { match ->
            placeholders[match.groupValues[1]]
                ?.let { MiniMessage.miniMessage().escapeTags(it.toString()) }
                ?: match.value
        }
    }

    private companion object {
        const val FILE = "messages.yml"
        val PLACEHOLDER = Regex("\\{([A-Za-z0-9_-]+)}")
    }
}
