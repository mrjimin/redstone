package io.github.mrjimin.redstone.paper.command.annotation

import io.github.mrjimin.redstone.annotations.Component

@Component
@Target(AnnotationTarget.CLASS)
annotation class Command(vararg val names: String, val description: String = "")

@Target(AnnotationTarget.FUNCTION)
annotation class Mapping(vararg val paths: String)

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class Permission(val value: String)

@Target(AnnotationTarget.FUNCTION)
annotation class Cooldown(val seconds: Int)

@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Greedy

@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Range(val min: Long = Long.MIN_VALUE, val max: Long = Long.MAX_VALUE)

@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Suggest(vararg val values: String, val from: String = "")