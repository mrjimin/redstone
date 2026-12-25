package io.github.mrjimin.redstone.paper.message

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import java.util.logging.Level
import java.util.logging.Logger

/** PlaceholderAPI through reflection, so that it is neither a dependency nor something to declare. */
internal class PlaceholderApi(private val logger: Logger) {
    private var warned = false

    /** The value of a token such as `%player_name%`, or null when nothing replaces it. */
    fun resolve(token: String, player: OfflinePlayer?): String? {
        val plugin = Bukkit.getPluginManager().getPlugin("PlaceholderAPI")?.takeIf { it.isEnabled } ?: return null
        return try {
            val api = plugin.javaClass.classLoader.loadClass("me.clip.placeholderapi.PlaceholderAPI")
            val method = api.getMethod("setPlaceholders", OfflinePlayer::class.java, String::class.java)
            (method.invoke(null, player, token) as String).takeIf { it != token }
        } catch (e: ReflectiveOperationException) {
            if (!warned) logger.log(Level.WARNING, "PlaceholderAPI failed for $token", e)
            warned = true
            null
        }
    }
}
