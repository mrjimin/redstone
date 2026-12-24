package io.github.mrjimin.redstone.config

/** Loads a configuration file as a map. */
fun interface ConfigSource {
    fun load(file: String): Map<String, Any?>
}
