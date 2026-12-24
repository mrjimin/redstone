package io.github.mrjimin.redstone.annotation

/** Marks the application class. */
@Target(AnnotationTarget.CLASS)
annotation class RedstoneApplication(
    vararg val scanBasePackages: String,
    val banner: Boolean = true,
)
