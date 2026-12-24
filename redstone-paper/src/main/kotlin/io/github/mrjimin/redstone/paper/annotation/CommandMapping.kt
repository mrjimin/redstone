package io.github.mrjimin.redstone.paper.annotation

@Target(AnnotationTarget.FUNCTION)
annotation class CommandMapping(vararg val paths: String)
