package io.github.mrjimin.redstone.event

import java.util.logging.Level
import java.util.logging.Logger
import kotlin.reflect.KClass

/** Sends [RedstoneEvent]s to their listeners, apart from the events of Bukkit. */
class EventBus {
    private class Listener(
        val type: Class<*>,
        val priority: Int,
        val ignoreCancelled: Boolean,
        val call: (RedstoneEvent) -> Unit,
    )

    @Volatile
    private var listeners = emptyList<Listener>()

    /** Also receives the subclasses of [type]. Lower [priority] runs first. Closing the result unsubscribes. */
    @Synchronized
    fun <T : RedstoneEvent> subscribe(
        type: KClass<T>,
        priority: Int = 0,
        ignoreCancelled: Boolean = false,
        listener: (T) -> Unit,
    ): AutoCloseable {
        @Suppress("UNCHECKED_CAST")
        val entry = Listener(type.java, priority, ignoreCancelled) { listener(it as T) }
        // Sorting keeps the order of listeners with the same priority.
        listeners = (listeners + entry).sortedBy { it.priority }
        return AutoCloseable { remove(entry) }
    }

    inline fun <reified T : RedstoneEvent> subscribe(
        priority: Int = 0,
        ignoreCancelled: Boolean = false,
        noinline listener: (T) -> Unit,
    ): AutoCloseable = subscribe(T::class, priority, ignoreCancelled, listener)

    /** Runs the listeners on this thread and returns [event]. A failing listener does not stop the others. */
    fun <T : RedstoneEvent> publish(event: T): T {
        listeners.forEach { listener ->
            if (!listener.type.isInstance(event)) return@forEach
            if (listener.ignoreCancelled && event is RedstoneCancellable && event.isCancelled) return@forEach
            try {
                listener.call(event)
            } catch (e: Exception) {
                Logger.getLogger("Redstone").log(Level.SEVERE, "A listener of ${event::class.simpleName} failed", e)
            }
        }
        return event
    }

    @Synchronized
    private fun remove(entry: Listener) {
        listeners = listeners - entry
    }
}
