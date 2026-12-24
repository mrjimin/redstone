package io.github.mrjimin.redstone.paper.annotation

@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Suggest(vararg val values: String, val from: String = "")
