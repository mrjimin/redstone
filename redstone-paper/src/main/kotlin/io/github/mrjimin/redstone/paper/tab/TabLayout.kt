package io.github.mrjimin.redstone.paper.tab

import io.github.mrjimin.redstone.paper.screen.AnimatedText
import io.github.mrjimin.redstone.paper.script.CompiledRequirement
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.configuration.ConfigurationSection

internal class TabGroup(
    val id: String,
    val requirements: List<CompiledRequirement>,
    val prefix: AnimatedText,
    val suffix: AnimatedText,
    val color: String?,
)

/** `tab.yml`. */
internal class TabLayout(
    val update: Int,
    val header: List<AnimatedText>,
    val footer: List<AnimatedText>,
    /** In the order they are written, which is the order of the list. */
    val groups: List<TabGroup>,
    val sort: Boolean,
    val nametag: Boolean,
    val number: AnimatedText?,
) {
    val texts: List<AnimatedText> =
        header + footer + groups.flatMap { listOf(it.prefix, it.suffix) } + listOfNotNull(number)

    companion object {
        private val KEYS = setOf("update_interval", "header", "footer", "groups", "sort", "nametag", "number")
        private val GROUP_KEYS = setOf("requirement", "prefix", "suffix", "color")

        fun read(section: ConfigurationSection, requirements: (Any?) -> List<CompiledRequirement>): TabLayout {
            check(section, KEYS)
            val update = section.getInt("update_interval", 20)
            require(update > 0) { "'update_interval' should be ticks" }
            val groups = section.getConfigurationSection("groups")?.let { groups ->
                groups.getKeys(false).map { id ->
                    val group = requireNotNull(groups.getConfigurationSection(id)) { "group $id is empty" }
                    check(group, GROUP_KEYS)
                    val color = group.getString("color")?.lowercase()
                    require(color == null || NamedTextColor.NAMES.value(color) != null) {
                        "unknown color: $color. Use a name such as red or gold"
                    }
                    TabGroup(
                        id,
                        requirements(group.get("requirement")),
                        AnimatedText.parse(group.get("prefix") ?: ""),
                        AnimatedText.parse(group.get("suffix") ?: ""),
                        color,
                    )
                }
            }.orEmpty()
            return TabLayout(
                update,
                section.getList("header").orEmpty().map { AnimatedText.parse(it) },
                section.getList("footer").orEmpty().map { AnimatedText.parse(it) },
                groups,
                section.getBoolean("sort", true),
                section.getBoolean("nametag", false),
                section.get("number")?.let { AnimatedText.parse(it) },
            )
        }

        private fun check(section: ConfigurationSection, keys: Set<String>) {
            val unknown = section.getKeys(false) - keys
            require(unknown.isEmpty()) { "unknown keys: ${unknown.joinToString()}" }
        }
    }
}
