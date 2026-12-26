package io.github.mrjimin.redstone.paper.stats

import java.math.BigDecimal
import java.util.UUID

/** `value_<stat>_<period>`, `rank_<stat>_<period>` or `top_<stat>_<period>_<position>_<name|value>`. */
internal fun StatBoard.resolve(expression: String, viewer: UUID?): String? {
    val parts = expression.lowercase().split('_')
    val kind = parts.first()
    val tail = if (kind == "top") 3 else 1
    if (kind !in listOf("value", "rank", "top") || parts.size < tail + 2) return null

    val stat = parts.subList(1, parts.size - tail).joinToString("_")
    val period = StatPeriod.entries.find { it.name.lowercase() == parts[parts.size - tail] } ?: return null
    if (kind != "top") {
        if (viewer == null) return "-"
        return if (kind == "value") formatNumber(value(viewer, stat, period))
        else ranking(stat, period).find { it.uuid == viewer }?.position?.toString() ?: "-"
    }

    val position = parts[parts.size - 2].toIntOrNull() ?: return null
    val rank = ranking(stat, period).getOrNull(position - 1)
    return when (parts.last()) {
        "name" -> rank?.name ?: "-"
        "value" -> rank?.let { formatNumber(it.value) } ?: "-"
        else -> null
    }
}

/** `3` rather than `3.0`. */
internal fun formatNumber(value: Double): String =
    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
