package io.github.mrjimin.redstone.paper.command

import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DurationParserTest {
    @Test
    fun readsUnits() {
        assertEquals(Duration.ofSeconds(95_400), parseDuration("1d2h30m"))
        assertEquals(Duration.ofMinutes(90), parseDuration("1시간30분"))
        assertEquals(Duration.ofSeconds(45), parseDuration("45S"))
    }

    @Test
    fun rejectsOtherText() {
        listOf("", "10", "m", "1h x", "-1m", "0s").forEach { assertNull(parseDuration(it)) }
    }
}
