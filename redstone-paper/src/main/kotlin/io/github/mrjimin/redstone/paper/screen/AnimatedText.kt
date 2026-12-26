package io.github.mrjimin.redstone.paper.screen

import org.bukkit.configuration.ConfigurationSection

/** A text whose frames change every [interval] ticks. */
internal class AnimatedText(val frames: List<String>, val interval: Int = DEFAULT_INTERVAL) {

    fun at(tick: Long): String = frames[((tick / interval) % frames.size).toInt()]

    /** The first tick after [tick] that shows another frame, or null. */
    fun nextChange(tick: Long): Long? = if (frames.size < 2) null else (tick / interval + 1) * interval

    companion object {
        private const val DEFAULT_INTERVAL = 10

        /** A text, or a map with `text` or `frames` and `interval`. [extra] are keys that are read elsewhere. */
        fun parse(value: Any?, extra: Set<String> = emptySet()): AnimatedText {
            val map = when (value) {
                null -> throw IllegalArgumentException("a text is missing")
                is ConfigurationSection -> value.getValues(false)
                is Map<*, *> -> value.mapKeys { it.key.toString() }
                is List<*> -> throw IllegalArgumentException("write a list of texts under 'frames'")
                else -> return AnimatedText(listOf(value.toString()))
            }
            val unknown = map.keys - setOf("text", "frames", "interval") - extra
            require(unknown.isEmpty()) { "unknown keys: ${unknown.joinToString()}" }
            val frames = map["frames"]?.let { frames ->
                require(frames is List<*> && frames.isNotEmpty()) { "'frames' should be a list of texts" }
                frames.map { it.toString() }
            } ?: listOf(requireNotNull(map["text"]) { "'text' or 'frames' is missing" }.toString())
            val interval = map["interval"]?.let {
                requireNotNull((it as? Number)?.toInt()?.takeIf { ticks -> ticks > 0 }) { "'interval' should be ticks" }
            }
            return AnimatedText(frames, interval ?: DEFAULT_INTERVAL)
        }
    }
}

/** The next tick after [tick] that has to be drawn: [update] ticks, or an earlier frame of [texts]. */
internal fun nextDraw(tick: Long, update: Int, texts: List<AnimatedText>): Long =
    texts.fold((tick / update + 1) * update) { next, text -> minOf(next, text.nextChange(tick) ?: next) }
