package io.github.mrjimin.redstone.paper.message

import kotlin.test.Test
import kotlin.test.assertEquals

class LangTest {
    private val catalog = LangCatalog(
        files = mapOf("ko_kr" to mapOf("hello" to "안녕"), "en_us" to mapOf("hello" to "Hi", "bye" to "Bye")),
        builtIn = mapOf("en_us" to mapOf("no" to "No"), "ko_kr" to mapOf("no" to "아니요")),
    )

    @Test
    fun choosesTheLocaleAndFallsBack() {
        assertEquals("안녕", catalog.find("hello", "ko_kr", "en_us"))
        assertEquals("Hi", catalog.find("hello", "en_gb", "ko_kr"))
        assertEquals("Bye", catalog.find("bye", "ko_kr", "en_us"))
        assertEquals("아니요", catalog.find("no", "ko_kr", "en_us"))
        assertEquals(null, catalog.find("unknown", "ko_kr", "en_us"))
    }

    @Test
    fun anUnknownLanguageReadsEnglish() {
        assertEquals("Hi", catalog.find("hello", "ja_jp", "ko_kr"))
        assertEquals("No", catalog.find("no", "ja_jp", "ko_kr"))
    }

    @Test
    fun listsKeysThatAFileLacks() {
        assertEquals(mapOf("ko_kr" to listOf("bye")), catalog.missing())
    }

    @Test
    fun aValueIsNeverReadAsAPlaceholder() {
        val text = formatText("{name} %server_online%", mapOf("name" to "%player_ip% {name}")) { "5" }

        assertEquals("%player_ip% {name} 5", text)
    }

    @Test
    fun unknownPlaceholdersStay() {
        assertEquals("100% {x} %a_b%", formatText("100% {x} %a_b%", emptyMap()) { null })
    }

    @Test
    fun fillsValuesBetweenPercentSigns() {
        val text = formatText("%name% has %value% %server_online%", mapOf("name" to "jimin", "value" to 3)) { "5" }

        assertEquals("jimin has 3 5", text)
    }
}
