package io.github.mrjimin.redstone.paper.cooldown

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.annotation.Qualifier
import io.github.mrjimin.redstone.paper.data.retire
import io.github.mrjimin.redstone.paper.data.saveEveryMinute
import kotlinx.coroutines.CoroutineScope
import org.bukkit.OfflinePlayer
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.time.Duration

/**
 * Cooldowns of players that are still there after a restart.
 * With redstone-database, servers that share the database share them.
 */
class Cooldowns internal constructor(
    private val plugin: JavaPlugin,
    @Qualifier("redstoneScope") private val scope: CoroutineScope,
) {
    private val file = File(plugin.dataFolder, "data/cooldowns.tsv")
    internal val store = CooldownStore(file)

    /**
     * Keeps the cooldowns in [storage] instead of the file of this server. [onChange] is called when
     * [flush] has something to write. Blocks while it reads them.
     */
    fun share(storage: SharedCooldowns, onChange: () -> Unit = {}) {
        store.share(storage, onChange)
        file.retire()
    }

    /** Writes shared cooldowns now. Blocks. */
    fun flush() = store.flush()

    /** Reads what other servers did, to the players of [owners] or to everyone. Blocks. */
    fun refresh(owners: List<String>? = null) = store.refresh(owners)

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
        require(key.length <= 191) { "A cooldown key cannot be longer than 191 characters" }
        return key
    }

    @PostConstruct
    fun schedule() = scope.saveEveryMinute(plugin.logger, store::save)

    @PreDestroy
    fun stop() = store.save()
}
