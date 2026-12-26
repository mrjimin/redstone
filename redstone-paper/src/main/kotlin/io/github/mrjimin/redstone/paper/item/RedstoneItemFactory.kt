package io.github.mrjimin.redstone.paper.item

import org.bukkit.inventory.ItemStack

/**
 * Makes the base of items from somewhere else, such as another item plugin.
 * Add `@ItemFactory("nexo")` and use `nexo:ruby` as the source of an item.
 */
fun interface RedstoneItemFactory {
    /** A new stack, or null when [reference] is unknown. */
    fun create(reference: String): ItemStack?
}
