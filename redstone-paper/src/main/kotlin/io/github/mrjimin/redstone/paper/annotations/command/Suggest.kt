package io.github.mrjimin.redstone.paper.annotations.command

@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Suggest(vararg val values: String)