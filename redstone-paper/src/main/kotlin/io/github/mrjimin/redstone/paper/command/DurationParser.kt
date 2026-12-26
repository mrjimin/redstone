package io.github.mrjimin.redstone.paper.command

import java.time.Duration

private val part = Regex("(\\d{1,9})(시간|일|분|초|d|h|m|s)")
private val seconds = mapOf(
    "d" to 86_400L, "일" to 86_400L, "h" to 3_600L, "시간" to 3_600L,
    "m" to 60L, "분" to 60L, "s" to 1L, "초" to 1L,
)

/** `1d2h30m`, `90s` or `1시간30분`. Null for anything else, and for zero. */
internal fun parseDuration(input: String): Duration? {
    val text = input.lowercase()
    val parts = part.findAll(text).toList()
    if (parts.isEmpty() || parts.joinToString("") { it.value } != text) return null
    val total = parts.sumOf { it.groupValues[1].toLong() * seconds.getValue(it.groupValues[2]) }
    return if (total > 0) Duration.ofSeconds(total) else null
}
