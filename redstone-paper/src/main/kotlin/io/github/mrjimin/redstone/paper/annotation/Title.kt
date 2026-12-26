package io.github.mrjimin.redstone.paper.annotation

/** Shows the text of a [Lang] function as a title. A second line is the subtitle. */
@Target(AnnotationTarget.FUNCTION)
annotation class Title(val fadeIn: Int = 10, val stay: Int = 70, val fadeOut: Int = 20)
