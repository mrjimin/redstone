package io.github.mrjimin.redstone.paper.annotation

/** Runs for the command itself, or for the sub commands in [value] such as `"add"` or `"item add"`. */
@Target(AnnotationTarget.FUNCTION)
annotation class Execute(vararg val value: String = [], val description: String = "")
