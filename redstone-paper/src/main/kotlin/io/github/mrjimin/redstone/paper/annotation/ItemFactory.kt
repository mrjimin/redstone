package io.github.mrjimin.redstone.paper.annotation

import io.github.mrjimin.redstone.annotation.Component

/** Names a [io.github.mrjimin.redstone.paper.item.RedstoneItemFactory]: items are `id:reference`. */
@Component
@Target(AnnotationTarget.CLASS)
annotation class ItemFactory(val id: String)
