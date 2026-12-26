package io.github.mrjimin.redstone.event

import kotlin.test.Test
import kotlin.test.assertEquals

class EventBusTest {
    private open class Ping : RedstoneEvent(), RedstoneCancellable {
        override var isCancelled = false
    }

    private class LoudPing : Ping()

    @Test
    fun runsListenersByPriorityAndSkipsCancelled() {
        val bus = EventBus()
        val calls = mutableListOf<String>()
        bus.subscribe<Ping>(priority = 2) { calls += "late" }
        bus.subscribe<Ping>(priority = 3, ignoreCancelled = true) { calls += "skipped" }
        bus.subscribe<Ping>(priority = 1) {
            calls += "early"
            it.isCancelled = true
        }

        bus.publish(LoudPing())

        assertEquals(listOf("early", "late"), calls)
    }

    @Test
    fun unsubscribes() {
        val bus = EventBus()
        var count = 0
        val subscription = bus.subscribe<Ping> { count++ }

        bus.publish(Ping())
        subscription.close()
        bus.publish(Ping())

        assertEquals(1, count)
    }
}
