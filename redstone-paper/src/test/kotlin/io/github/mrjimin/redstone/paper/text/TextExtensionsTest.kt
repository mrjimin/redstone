package io.github.mrjimin.redstone.paper.text

import kotlin.test.Test
import kotlin.test.assertEquals

class TextExtensionsTest {
    @Test
    fun convertsLegacyCodes() {
        assertEquals("<green>Hi <#ff5555>there", legacyToMiniMessage("&aHi §#ff5555there"))
        assertEquals("<red>A", legacyToMiniMessage("&CA"))
    }

    @Test
    fun colorEndsDecorations() {
        assertEquals("<green><bold>A</bold><red>B", legacyToMiniMessage("&a&lA&cB"))
    }

    @Test
    fun keepsPlainAmpersand() {
        assertEquals("Tom & Jerry", legacyToMiniMessage("Tom & Jerry"))
    }
}
