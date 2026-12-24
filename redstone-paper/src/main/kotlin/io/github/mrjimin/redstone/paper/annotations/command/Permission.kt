package io.github.mrjimin.redstone.paper.annotations.command

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class Permission(val value: String)