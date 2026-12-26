package io.github.mrjimin.redstone.paper.script

private val comparison = Regex("(.+?)\\s+(>=|<=|==|!=|>|<)\\s+(.+)")

/** `left >= right`. Numbers are compared as numbers; other texts only with `==` and `!=`. */
internal fun parseComparison(text: String): ((fill: (String) -> String) -> Boolean) {
    val (left, operator, right) = requireNotNull(comparison.matchEntire(text.trim())) {
        "'$text' is not a comparison such as %player_level% >= 10"
    }.destructured
    return { fill -> compare(fill(left), operator, fill(right)) }
}

private fun compare(left: String, operator: String, right: String): Boolean {
    val a = left.replace(",", "").toDoubleOrNull()
    val b = right.replace(",", "").toDoubleOrNull()
    if (a == null || b == null) {
        return when (operator) {
            "==" -> left.equals(right, ignoreCase = true)
            "!=" -> !left.equals(right, ignoreCase = true)
            else -> false
        }
    }
    return when (operator) {
        ">=" -> a >= b
        "<=" -> a <= b
        ">" -> a > b
        "<" -> a < b
        "==" -> a == b
        else -> a != b
    }
}
