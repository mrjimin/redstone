package io.github.mrjimin.redstone.paper.annotation

import org.bukkit.event.EventPriority

/**
 * Receives the event type of the only parameter: an event of Bukkit, or a RedstoneEvent of the event bus.
 *
 * A suspend function runs on the calling thread until it first suspends, then continues on the main thread.
 * Cancel the event before that.
 */
@Target(AnnotationTarget.FUNCTION)
annotation class Subscribe(
    val priority: EventPriority = EventPriority.NORMAL,
    val ignoreCancelled: Boolean = false,
)
