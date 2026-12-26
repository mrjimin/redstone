package io.github.mrjimin.redstone.paper.cooldown

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class CooldownStoreTest {
    private var now = 1_000L

    @Test
    fun staysAfterARestart() {
        val file = File.createTempFile("cooldowns", ".tsv")
        val store = CooldownStore(file) { now }

        assertEquals(0L, store.tryUse("jimin", "gift", 10))
        assertEquals(10_000L, store.tryUse("jimin", "gift", 10))
        store.save()
        now += 4_000

        assertEquals(6_000L, CooldownStore(file) { now }.remaining("jimin", "gift"))
        file.delete()
    }

    @Test
    fun endsAndResets() {
        val store = CooldownStore(null) { now }

        store.start("jimin", "a", 1)
        now += 1_000
        assertEquals(0L, store.remaining("jimin", "a"))

        store.start("jimin", "a", 1)
        store.reset("jimin", "a")
        assertEquals(0L, store.remaining("jimin", "a"))
    }
}
