package io.github.mrjimin.redstone.paper.scheduler

import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class DailyTimeTest {
    private val zone = ZoneId.of("Asia/Seoul")
    private fun at(day: Int, hour: Int) = ZonedDateTime.of(2026, 12, day, hour, 0, 0, 0, zone)

    @Test
    fun picksTheNextOccurrence() {
        assertEquals(at(26, 12), nextDaily(at(26, 9), LocalTime.NOON))
        assertEquals(at(27, 12), nextDaily(at(26, 12), LocalTime.NOON))
        assertEquals(at(27, 0), nextDaily(at(26, 23), LocalTime.MIDNIGHT))
    }
}
