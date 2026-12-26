package io.github.mrjimin.redstone.paper.annotation

import io.github.mrjimin.redstone.paper.item.ItemTrigger

/**
 * A function of an item class that runs when a player uses the item.
 * Its parameters can be a `Player` and an [io.github.mrjimin.redstone.paper.item.ItemUse].
 */
@Target(AnnotationTarget.FUNCTION)
annotation class OnUse(vararg val value: ItemTrigger)
