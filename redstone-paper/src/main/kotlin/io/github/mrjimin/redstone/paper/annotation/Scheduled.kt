package io.github.mrjimin.redstone.paper.annotation

/** Repeats a suspend function in the background. Times are in seconds. */
@Target(AnnotationTarget.FUNCTION)
annotation class Scheduled(
    val fixedDelay: Long,
    val initialDelay: Long = 0,
)
