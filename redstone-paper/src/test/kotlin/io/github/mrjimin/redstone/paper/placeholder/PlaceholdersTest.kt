package io.github.mrjimin.redstone.paper.placeholder

import io.github.mrjimin.redstone.paper.annotation.Placeholder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private class Sample {
    @Placeholder("top")
    fun top(rank: String) = "rank $rank"

    @Placeholder("top_name")
    fun topName() = "jimin"

    @Placeholder("count")
    fun count() = 3
}

class PlaceholdersTest {
    private val placeholders = Placeholders(listOf(Sample()))

    @Test
    fun prefersTheLongestName() {
        assertEquals("jimin", placeholders.resolve(null, "top_name"))
        assertEquals("rank 2", placeholders.resolve(null, "top_2"))
        assertEquals("3", placeholders.resolve(null, "COUNT"))
        assertNull(placeholders.resolve(null, "other"))
    }
}
