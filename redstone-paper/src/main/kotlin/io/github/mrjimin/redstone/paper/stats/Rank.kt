package io.github.mrjimin.redstone.paper.stats

import java.util.*

/** A place of a leaderboard. [position] starts at 1. */
data class Rank(val position: Int, val uuid: UUID, val name: String, val value: Double)
