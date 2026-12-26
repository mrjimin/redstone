package io.github.mrjimin.redstone.paper.annotation

import io.github.mrjimin.redstone.annotation.Component

/** Names a [io.github.mrjimin.redstone.paper.item.RedstoneItemAction] for use in items.yml. */
@Component
@Target(AnnotationTarget.CLASS)
annotation class ItemAction(val name: String)
