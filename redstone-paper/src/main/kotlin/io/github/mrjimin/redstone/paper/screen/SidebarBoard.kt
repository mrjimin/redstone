package io.github.mrjimin.redstone.paper.screen

import io.github.mrjimin.redstone.paper.script.CompiledRequirement
import org.bukkit.configuration.ConfigurationSection

internal class BoardLine(val text: AnimatedText, val right: AnimatedText?)

/** One `sidebars/<id>.yml`. */
internal class SidebarBoard(
    val id: String,
    val priority: Int,
    val auto: Boolean,
    val requirements: List<CompiledRequirement>,
    val update: Int,
    val title: AnimatedText,
    val numbers: Boolean,
    val lines: List<BoardLine>,
    val commands: List<String>,
) {
    val texts: List<AnimatedText> = listOf(title) + lines.flatMap { listOfNotNull(it.text, it.right) }

    companion object {
        private val KEYS = setOf(
            "priority", "auto", "requirement", "update_interval", "title", "numbers", "lines", "toggle_command",
        )
        private val COMMAND = Regex("[a-z0-9_-]+")

        fun read(
            id: String,
            section: ConfigurationSection,
            requirements: (Any?) -> List<CompiledRequirement>,
        ): SidebarBoard {
            val unknown = section.getKeys(false) - KEYS
            require(unknown.isEmpty()) { "unknown keys: ${unknown.joinToString()}" }
            val update = section.getInt("update_interval", 20)
            require(update > 0) { "'update_interval' should be ticks" }
            val numbers = section.getString("numbers") ?: "hidden"
            require(numbers == "hidden" || numbers == "shown") { "'numbers' is 'hidden' or 'shown'" }
            val lines = section.getList("lines").orEmpty().map { line ->
                val right = when (line) {
                    is Map<*, *> -> line["right"]
                    else -> null
                }
                BoardLine(AnimatedText.parse(line, setOf("right")), right?.let { AnimatedText.parse(it) })
            }
            val commands = when (val written = section.get("toggle_command")) {
                null -> emptyList()
                is List<*> -> written.map { it.toString() }
                else -> listOf(written.toString())
            }
            commands.forEach { require(COMMAND.matches(it)) { "'$it' cannot be a command" } }
            return SidebarBoard(
                id,
                section.getInt("priority"),
                section.getBoolean("auto", true),
                requirements(section.get("requirement")),
                update,
                AnimatedText.parse(section.get("title")),
                numbers == "shown",
                lines,
                commands,
            )
        }
    }
}
