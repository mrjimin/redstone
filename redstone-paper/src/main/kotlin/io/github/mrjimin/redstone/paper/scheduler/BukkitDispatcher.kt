package io.github.mrjimin.redstone.paper.scheduler

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.bukkit.entity.Entity
import org.bukkit.plugin.java.JavaPlugin
import kotlin.coroutines.CoroutineContext

private val folia = runCatching { Class.forName("io.papermc.paper.threadedregions.RegionizedServer") }.isSuccess

/** Dispatcher of the server main thread, or of the global region on Folia. */
class BukkitDispatcher internal constructor(private val plugin: JavaPlugin) : CoroutineDispatcher() {

    internal val isFolia: Boolean get() = folia

    /** The thread that owns [entity]. On Paper this is the main thread. */
    fun of(entity: Entity): CoroutineDispatcher = if (folia) EntityDispatcher(plugin, entity) else this

    /** Runs [task] on the next tick, on the thread of [entity]. */
    internal fun later(entity: Entity, task: () -> Unit) {
        if (folia) entity.scheduler.run(plugin, { task() }, null)
        else plugin.server.scheduler.runTask(plugin, Runnable { task() })
    }

    /** Runs [task] after [ticks], on the thread of [entity]. */
    internal fun later(entity: Entity, ticks: Long, task: () -> Unit) {
        if (folia) entity.scheduler.runDelayed(plugin, { task() }, null, ticks)
        else plugin.server.scheduler.runTaskLater(plugin, Runnable { task() }, ticks)
    }

    override fun isDispatchNeeded(context: CoroutineContext) =
        if (folia) !plugin.server.isGlobalTickThread else !plugin.server.isPrimaryThread

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        if (!plugin.isEnabled) return stopped(context, block)
        if (folia) plugin.server.globalRegionScheduler.execute(plugin, block)
        else plugin.server.scheduler.runTask(plugin, block)
    }
}

private class EntityDispatcher(private val plugin: JavaPlugin, private val entity: Entity) : CoroutineDispatcher() {

    override fun isDispatchNeeded(context: CoroutineContext) = !plugin.server.isOwnedByCurrentRegion(entity)

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        if (!plugin.isEnabled) return stopped(context, block)
        val retired = Runnable { stopped(context, block) }
        if (entity.scheduler.run(plugin, { block.run() }, retired) == null) stopped(context, block)
    }
}

/** A coroutine that can no longer reach its thread is cancelled and finishes elsewhere. */
private fun stopped(context: CoroutineContext, block: Runnable) {
    context.cancel()
    Dispatchers.IO.dispatch(context, block)
}
