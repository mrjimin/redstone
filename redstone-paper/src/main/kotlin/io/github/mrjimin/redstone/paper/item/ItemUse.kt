package io.github.mrjimin.redstone.paper.item

import org.bukkit.block.Block
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.inventory.ItemStack

/** One use of an item. Call [cancel] before the first suspension point. */
class ItemUse internal constructor(
    val player: Player,
    val item: RedstoneItem,
    val stack: ItemStack,
    val trigger: ItemTrigger,
    val block: Block?,
    val entity: Entity?,
    private val event: Cancellable,
) {
    /** Stops what the game would do, such as placing the block or dropping the item. */
    fun cancel() {
        event.isCancelled = true
    }
}
