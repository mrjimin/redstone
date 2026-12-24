package io.github.mrjimin.redstone.paper.annotations.command

@Target(AnnotationTarget.FUNCTION)
annotation class Subcommand(vararg val paths: String)