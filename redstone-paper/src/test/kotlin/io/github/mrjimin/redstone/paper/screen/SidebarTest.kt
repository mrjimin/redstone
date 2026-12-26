package io.github.mrjimin.redstone.paper.screen

import net.kyori.adventure.text.Component
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SidebarTest {
    private val title = Component.text("title")

    private fun row(text: String) = SidebarRow(Component.text(text), Component.empty())

    @Test
    fun framesChangeAtTheirInterval() {
        val text = AnimatedText.parse(mapOf("frames" to listOf("a", "b"), "interval" to 5))

        assertEquals(listOf("a", "a", "b", "a"), listOf(0L, 4L, 5L, 10L).map(text::at))
        assertEquals(5L, nextDraw(0, 20, listOf(text)))
        assertEquals(20L, nextDraw(0, 20, listOf(AnimatedText.parse("still"))))
    }

    @Test
    fun rejectsATextThatIsWrittenWrong() {
        assertFailsWith<IllegalArgumentException> { AnimatedText.parse(mapOf("frame" to "a")) }
        assertFailsWith<IllegalArgumentException> { AnimatedText.parse(mapOf("frames" to emptyList<String>())) }
    }

    @Test
    fun sendsOnlyWhatChanged() {
        val packets = FakePackets()
        val sidebar = PacketSidebar(viewer, packets, "side")

        sidebar.draw(title, listOf(row("a"), row("b")))
        assertEquals(listOf("create side SIDEBAR", "score rs0 2", "score rs1 1"), packets.take())

        sidebar.draw(title, listOf(row("a"), row("c")))
        assertEquals(listOf("score rs1 1"), packets.take())

        sidebar.draw(title, listOf(row("a")))
        assertEquals(listOf("score rs0 1", "reset rs1"), packets.take())

        sidebar.remove()
        sidebar.remove()
        assertEquals(listOf("remove side"), packets.take())
    }
}
