package io.github.mrjimin.redstone.paper.item

/** How a player used an item. A sneaking click falls back to the plain one. */
enum class ItemTrigger {
    RIGHT_CLICK,
    LEFT_CLICK,
    SHIFT_RIGHT_CLICK,
    SHIFT_LEFT_CLICK,
    HIT,
    DROP,
}
