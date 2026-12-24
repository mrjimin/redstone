package io.github.mrjimin.redstone.paper.annotation

@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Range(val min: Long = Long.MIN_VALUE, val max: Long = Long.MAX_VALUE)
