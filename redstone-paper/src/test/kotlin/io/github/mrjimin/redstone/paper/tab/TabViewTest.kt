package io.github.mrjimin.redstone.paper.tab

import io.github.mrjimin.redstone.paper.screen.FakePackets
import io.github.mrjimin.redstone.paper.screen.NameTeam
import io.github.mrjimin.redstone.paper.screen.viewer
import net.kyori.adventure.text.Component
import kotlin.test.Test
import kotlin.test.assertEquals

class TabViewTest {
    private fun entry(name: String, team: String, number: String) = TabEntry(
        name,
        NameTeam(team, name, Component.text("["), Component.empty(), null),
        Component.text(number),
    )

    @Test
    fun followsThePlayers() {
        val packets = FakePackets()
        val view = TabView(viewer, packets, "list")

        view.sync(listOf(entry("jimin", "a", "1")))
        assertEquals(listOf("team a", "create list LIST", "score jimin 0"), packets.take())

        view.sync(listOf(entry("jimin", "a", "1")))
        assertEquals(emptyList<String>(), packets.take())

        view.sync(listOf(entry("jimin", "b", "2")))
        assertEquals(listOf("leave a", "team b", "score jimin 0"), packets.take())

        view.sync(emptyList())
        assertEquals(listOf("leave b", "remove list"), packets.take())
    }
}
