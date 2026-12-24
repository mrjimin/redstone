package io.github.mrjimin.redstone.paper.annotations.command

import io.github.mrjimin.redstone.annotations.Component

@Component
@Target(AnnotationTarget.CLASS)
annotation class Command(
    vararg val names: String,
    val description: String = ""
)