package io.github.mrjimin.redstone.paper

import io.github.mrjimin.redstone.annotation.RedstoneApplication

/** The class with `@RedstoneApplication`. A test loads a generated subclass of it. */
internal fun applicationClass(type: Class<*>): Class<*> =
    generateSequence(type) { it.superclass }
        .firstOrNull { it.isAnnotationPresent(RedstoneApplication::class.java) } ?: type
