package io.github.mrjimin.redstone.paper.script

import io.github.mrjimin.redstone.paper.item.Snbt
import kotlin.test.Test
import kotlin.test.assertEquals

class SnbtTest {
    @Test
    fun writesYamlValues() {
        val value = mapOf("minecraft:a" to listOf(1, 2.5, true, "x\"y"), "b" to mapOf("c" to 5L))

        assertEquals("""{"minecraft:a":[1,2.5,true,"x\"y"],b:{c:5L}}""", Snbt.write(value))
    }

    @Test
    fun writesComponents() {
        assertEquals("rarity=\"epic\"", Snbt.component("rarity", "epic"))
        assertEquals("!food", Snbt.component("!food", null))
    }
}
