package io.github.mrjimin.redstone.paper.cooldown

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.paper.data.saveEveryMinute
import kotlinx.coroutines.CoroutineScope
import org.bukkit.OfflinePlayer
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.time.Duration

/** Cooldowns of players that are still there after a restart. */
class Cooldowns internal constructor(
    private val plugin: JavaPlugin,
    @Qualifier("redstoneScope") private val scope: CoroutineScope,
) {
    internal val store = CooldownStore(File(plugin.dataFolder, "data/cooldowns.tsv"))

    /** Zero when the player is not waiting. */
    fun remaining(player: OfflinePlayer, key: String): Duration =
        Duration.ofMillis(store.remaining(player.uniqueId.toString(), check(key)))

    fun start(player: OfflinePlayer, key: String, duration: Duration) =
        store.start(player.uniqueId.toString(), check(key), duration.seconds)

    fun reset(player: OfflinePlayer, key: String) = store.reset(player.uniqueId.toString(), check(key))

    /** True when the player was not waiting; the cooldown starts then. */
    fun tryUse(player: OfflinePlayer, key: String, duration: Duration): Boolean =
        store.tryUse(player.uniqueId.toString(), check(key), duration.seconds) == 0L

    private fun check(key: String): String {
        require(key.none { it == '\t' || it == '\n' || it == '\r' }) { "A cooldown key cannot have tabs or new lines" }
        return key
    }

    @PostConstruct
    fun schedule() = scope.saveEveryMinute(plugin.logger, store::save)

    @PreDestroy
    fun stop() = store.save()
}
