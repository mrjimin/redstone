package io.github.mrjimin.redstone.annotation

import kotlin.reflect.KClass

/** Marks the application class. */
@Target(AnnotationTarget.CLASS)
annotation class RedstoneApplication(
    vararg val scanBasePackages: String,
    val banner: Boolean = true,
    val exclude: Array<KClass<*>> = [],
)
