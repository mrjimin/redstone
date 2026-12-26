package io.github.mrjimin.redstone.paper.annotation

import io.github.mrjimin.redstone.annotation.Component

/**
 * Registers a [io.github.mrjimin.redstone.paper.item.RedstoneItem]: a subclass of it, or a function
 * of a component that returns one.
 */
@Component
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class Item(val id: String)
