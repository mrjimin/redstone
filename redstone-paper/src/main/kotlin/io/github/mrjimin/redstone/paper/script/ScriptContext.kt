package io.github.mrjimin.redstone.paper.script

import io.github.mrjimin.redstone.paper.item.ItemUse
import org.bukkit.entity.Player

/** One run of a script for [player]. */
class ScriptContext internal constructor(
    val player: Player,
    /** The use of the item that runs the script, or null in a menu. */
    val use: ItemUse? = null,
    /** The values of the entry of a page, such as `name`. */
    val values: Map<String, String> = emptyMap(),
) {
    /** Stops what the game would do with the item. */
    fun cancel() {
        use?.cancel()
    }

    /** [text] with `%player%`, `{player}` and the [values] of this run filled in. */
    fun fill(text: String): String {
        val filled = text.replace("%player%", player.name).replace("{player}", player.name)
        return values.entries.fold(filled) { result, (key, value) -> result.replace("%$key%", value) }
    }
}
