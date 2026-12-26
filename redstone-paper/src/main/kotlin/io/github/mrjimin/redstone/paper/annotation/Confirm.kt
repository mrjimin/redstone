package io.github.mrjimin.redstone.paper.annotation

/** The command runs only when the sender types it again within [seconds]. */
@Target(AnnotationTarget.FUNCTION)
annotation class Confirm(val seconds: Int = 10)
