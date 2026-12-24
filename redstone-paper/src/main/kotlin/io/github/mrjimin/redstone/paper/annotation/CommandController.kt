package io.github.mrjimin.redstone.paper.annotation

import io.github.mrjimin.redstone.annotation.Component

/** A command. The first name is the label, the rest are aliases. */
@Component
@Target(AnnotationTarget.CLASS)
annotation class CommandController(vararg val names: String, val description: String = "")
