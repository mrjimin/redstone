package io.github.mrjimin.redstone.paper.stats

import java.io.File
import java.time.LocalDate
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StatBoardTest {
    // A Wednesday.
    private var today = LocalDate.of(2026, 12, 23)
    private val jimin = UUID.randomUUID()
    private val other = UUID.randomUUID()

    @Test
    fun startsAgainWithEachPeriod() {
        val board = StatBoard(null) { today }
        board.add(jimin, "jimin", "mined", 5.0)

        today = today.plusDays(1)
        assertEquals(0.0, board.value(jimin, "mined", StatPeriod.DAILY))
        assertEquals(5.0, board.value(jimin, "mined", StatPeriod.WEEKLY))

        today = today.plusDays(4)
        assertEquals(0.0, board.value(jimin, "mined", StatPeriod.WEEKLY))
        assertEquals(5.0, board.value(jimin, "mined", StatPeriod.MONTHLY))
        assertEquals(5.0, board.value(jimin, "mined", StatPeriod.TOTAL))
    }

    @Test
    fun ranksPlayersAndSavesThem() {
        val file = File.createTempFile("stats", ".tsv")
        val board = StatBoard(file) { today }
        board.add(jimin, "jimin", "blocks_mined", 2.0)
        board.add(other, "other", "blocks_mined", 7.0)
        board.save()

        val loaded = StatBoard(file) { today }

        assertEquals("other", loaded.resolve("top_blocks_mined_total_1_name", null))
        assertEquals("2", loaded.resolve("top_blocks_mined_weekly_2_value", null))
        assertEquals("-", loaded.resolve("top_blocks_mined_total_3_name", null))
        assertEquals("2", loaded.resolve("rank_blocks_mined_total", jimin))
        assertEquals("7", loaded.resolve("value_blocks_mined_daily", other))
        assertNull(loaded.resolve("value_blocks_mined_yearly", other))
        file.delete()
    }
}
