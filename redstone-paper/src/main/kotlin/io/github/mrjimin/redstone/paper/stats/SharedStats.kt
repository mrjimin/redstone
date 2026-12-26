package io.github.mrjimin.redstone.paper.stats

import java.util.UUID

/** Statistics that several servers share. redstone-database provides one. Both functions block. */
interface SharedStats {
    /** Writes [changes] in their order. */
    fun save(changes: List<StatChange>)

    /** Every value whose stamp is the one of its period in [stamps]. */
    fun load(stamps: Map<StatPeriod, String>): List<StatValue>
}

/** A value of one player in one period. [stamp] is the same for every day of that period. */
data class StatValue(
    val player: UUID,
    val name: String?,
    val stat: String,
    val period: StatPeriod,
    val stamp: String,
    val value: Double,
)

/** [value] is added, replaces the stored one, or is only written when nothing newer is stored. */
data class StatChange(val value: StatValue, val kind: Kind) {
    enum class Kind { ADD, SET, IMPORT }
}
