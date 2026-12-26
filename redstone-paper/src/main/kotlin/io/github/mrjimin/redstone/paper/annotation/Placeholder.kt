package io.github.mrjimin.redstone.paper.annotation

/**
 * A PlaceholderAPI placeholder `%<plugin>_<name>%` of a bean function. The function can take an
 * `OfflinePlayer` or `Player`, then a `String` that receives the rest of `%<plugin>_<name>_<rest>%`.
 */
@Target(AnnotationTarget.FUNCTION)
annotation class Placeholder(val name: String)
