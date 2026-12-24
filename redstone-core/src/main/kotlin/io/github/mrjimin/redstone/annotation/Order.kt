package io.github.mrjimin.redstone.annotation

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class Order(val value: Int)
