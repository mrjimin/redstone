package io.github.mrjimin.redstone.paper.annotations.command

@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class TabComplete(
    vararg val values: String,
    val from: String = ""
)