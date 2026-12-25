package io.github.mrjimin.redstone.paper.annotation

/**
 * Runs for the command itself, or for the sub commands in [value] such as `"add"` or `"item add"`.
 * A [description] may be a key of the language files, and then each player reads their own language.
 */
@Target(AnnotationTarget.FUNCTION)
annotation class Execute(vararg val value: String = [], val description: String = "")
