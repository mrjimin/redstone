package io.github.mrjimin.redstone.paper.item

import org.bukkit.configuration.ConfigurationSection

/** Turns YAML values into the SNBT of the `/give` command, so that every data component can be written. */
internal object Snbt {
    private val plainKey = Regex("[A-Za-z0-9_+-]+")

    /** `name=value`, or `!name`, which removes a component that the material has. */
    fun component(name: String, value: Any?): String =
        if (name.startsWith("!")) name else "$name=${write(value)}"

    fun write(value: Any?): String = when (value) {
        is ConfigurationSection -> compound(value.getKeys(false).associateWith { value.get(it) })
        is Map<*, *> -> compound(value.entries.associate { "${it.key}" to it.value })
        is List<*> -> value.joinToString(",", "[", "]", transform = ::write)
        is Boolean, is Int, is Float, is Double -> value.toString()
        is Long -> "${value}L"
        null -> throw IllegalArgumentException("a component value is missing")
        else -> quote(value.toString())
    }

    private fun compound(entries: Map<String, Any?>): String =
        entries.entries.joinToString(",", "{", "}") { (key, value) ->
            val name = if (plainKey.matches(key)) key else quote(key)
            "$name:${write(value)}"
        }

    private fun quote(text: String): String =
        "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""
}
