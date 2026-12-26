package io.github.mrjimin.redstone.paper.stats

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** How long a value of a leaderboard counts. Weeks start on Monday. */
enum class StatPeriod {
    DAILY, WEEKLY, MONTHLY, TOTAL;

    /** The same for every day of one period. */
    internal fun stamp(today: LocalDate): String = when (this) {
        DAILY -> today.toString()
        WEEKLY -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString()
        MONTHLY -> today.toString().substring(0, 7)
        TOTAL -> "-"
    }
}
