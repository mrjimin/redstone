package io.github.mrjimin.redstone.paper.stats

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SharedStatBoardTest {
    private class Memory : SharedStats {
        val values = HashMap<Triple<UUID, String, StatPeriod>, StatValue>()
        var broken = false

        override fun save(changes: List<StatChange>) {
            check(!broken) { "no connection" }
            changes.forEach { (value, kind) ->
                val key = Triple(value.player, value.stat, value.period)
                val old = values[key]
                if (kind == StatChange.Kind.IMPORT && old != null) return@forEach
                val before = if (kind == StatChange.Kind.ADD) old?.value ?: 0.0 else 0.0
                values[key] = value.copy(value = before + value.value)
            }
        }

        override fun load(stamps: Map<StatPeriod, String>) = values.values.toList()
    }

    private val uuid = UUID.randomUUID()

    private fun StatBoard.total() = value(uuid, "kills", StatPeriod.TOTAL)

    @Test
    fun serversAddUp() {
        val storage = Memory()
        val first = StatBoard(null).apply { share(storage) }
        val second = StatBoard(null).apply { share(storage) }

        first.add(uuid, "Steve", "kills", 2.0)
        second.add(uuid, "Steve", "kills", 3.0)
        first.sync()
        second.sync()
        first.sync()

        assertEquals(5.0, first.total())
        assertEquals(5.0, second.total())
    }

    @Test
    fun keepsChangesUntilTheStorageWorks() {
        val storage = Memory()
        val board = StatBoard(null).apply { share(storage) }

        storage.broken = true
        board.add(uuid, "Steve", "kills", 1.0)
        assertFailsWith<IllegalStateException> { board.sync() }
        board.add(uuid, "Steve", "kills", 1.0)
        storage.broken = false
        board.sync()

        assertEquals(2.0, board.total())
    }
}
