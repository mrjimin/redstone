package io.github.mrjimin.redstone.paper.scheduler

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.bukkit.plugin.java.JavaPlugin
import kotlin.coroutines.CoroutineContext

/** Dispatcher of the server main thread. */
class BukkitDispatcher internal constructor(private val plugin: JavaPlugin) : CoroutineDispatcher() {

    override fun isDispatchNeeded(context: CoroutineContext) = !plugin.server.isPrimaryThread

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        if (plugin.isEnabled) {
            plugin.server.scheduler.runTask(plugin, block)
        } else {
            context.cancel()
            Dispatchers.IO.dispatch(context, block)
        }
    }
}
