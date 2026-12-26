package io.github.mrjimin.redstone.paper.script

import io.github.mrjimin.redstone.paper.item.ItemUse
import org.bukkit.entity.Player

/** One run of a script for [player]. */
class ScriptContext internal constructor(
    val player: Player,
    /** The use of the item that runs the script, or null in a menu. */
    val use: ItemUse? = null,
) {
    /** Stops what the game would do with the item. */
    fun cancel() {
        use?.cancel()
    }

    /** [text] with `{player}` filled in. */
    fun fill(text: String): String = text.replace("{player}", player.name)
}
