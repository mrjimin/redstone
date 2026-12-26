package io.github.mrjimin.redstone.paper.menu

/** `13`, `0-8` or `0-8, 18, 26`. */
internal fun parseSlots(text: String, size: Int): List<Int> =
    text.split(',').flatMap { part ->
        val bounds = part.split('-').map { it.trim().toIntOrNull() }
        require(bounds.size in 1..2 && bounds.all { it != null }) { "'$text' is not a list of slots such as 0-8, 18" }
        val first = bounds.first()!!
        val last = bounds.last()!!
        require(first <= last && first >= 0 && last < size) { "slots must be between 0 and ${size - 1}: $text" }
        (first..last).toList()
    }.distinct()
