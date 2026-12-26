package io.github.mrjimin.redstone.paper.script

import io.github.mrjimin.redstone.paper.menu.parseSlots
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ScriptParsingTest {
    @Test
    fun readsALine() {
        assertEquals(Step("permission", "shop.vip", true), parseRequirement("!permission: shop.vip"))
        assertEquals(Step("message", "a: b"), parseAction("[message] a: b"))
        assertEquals(Step("cancel", ""), parseAction("[cancel]"))
        assertFailsWith<IllegalArgumentException> { parseAction("message: a") }
    }

    @Test
    fun comparesNumbersAndTexts() {
        val values = mapOf("%level%" to "12", "%name%" to "Jimin")
        fun test(text: String) = parseComparison(text).invoke { values[it] ?: it }

        assertEquals(true, test("%level% >= 10"))
        assertEquals(false, test("%level% < 10"))
        assertEquals(true, test("%name% == jimin"))
        assertEquals(false, test("%name% > 3"))
        assertFailsWith<IllegalArgumentException> { parseComparison("level") }
    }

    @Test
    fun readsSlots() {
        assertEquals(listOf(0, 1, 2, 8), parseSlots("0-2, 8, 1", 9))
        assertFailsWith<IllegalArgumentException> { parseSlots("9", 9) }
        assertFailsWith<IllegalArgumentException> { parseSlots("a", 9) }
    }
}
