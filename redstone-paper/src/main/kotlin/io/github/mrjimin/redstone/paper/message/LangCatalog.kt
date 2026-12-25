package io.github.mrjimin.redstone.paper.message

/** Texts by locale. [files] are those of the plugin, [builtIn] those of Redstone. */
internal class LangCatalog(
    private val files: Map<String, Map<String, String>>,
    private val builtIn: Map<String, Map<String, String>>,
) {
    /** The language of the viewer, then English, then the default of the plugin. */
    fun find(key: String, locale: String, default: String): String? {
        val english = match(ENGLISH) ?: ENGLISH
        val fallback = match(default) ?: default
        // A player of an unknown language reads English, unless the plugin has no English file.
        val preferred = match(locale)
            ?: if (files.isEmpty() || files.keys.any { it.startsWith("en") }) english else fallback
        return sequenceOf(preferred, english, fallback)
            .firstNotNullOfOrNull { files[it]?.get(key) ?: builtIn[it]?.get(key) }
            ?: files.toSortedMap().values.firstNotNullOfOrNull { it[key] }
    }

    /** Keys of the plugin that one of its files has and another does not, by locale. */
    fun missing(): Map<String, List<String>> {
        val redstone = builtIn.values.flatMapTo(HashSet()) { it.keys }
        val all = files.values.flatMapTo(HashSet()) { it.keys } - redstone
        return files.toSortedMap()
            .mapValues { (_, texts) -> (all - texts.keys).sorted() }
            .filterValues { it.isNotEmpty() }
    }

    /** `en_gb` uses `en_us` when there is no file of its own. */
    private fun match(locale: String): String? {
        val known = files.keys + builtIn.keys
        if (locale in known) return locale
        val language = locale.substringBefore('_')
        return known.filter { it.substringBefore('_') == language }.minOrNull()
    }

    private companion object {
        const val ENGLISH = "en_us"
    }
}
