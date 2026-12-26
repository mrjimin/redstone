package io.github.mrjimin.redstone.paper.scheduler

import java.time.LocalTime
import java.time.ZonedDateTime

/** The first moment after [now] with the clock at [time]. */
internal fun nextDaily(now: ZonedDateTime, time: LocalTime): ZonedDateTime {
    val today = now.toLocalDate().atTime(time).atZone(now.zone)
    return if (today.isAfter(now)) today else now.toLocalDate().plusDays(1).atTime(time).atZone(now.zone)
}
