package io.github.mrjimin.redstone.exposed.annotation

import io.github.mrjimin.redstone.annotation.Component

/** Creates the annotated Exposed table at startup when it does not exist. */
@Component
@Target(AnnotationTarget.CLASS)
annotation class ExposedTable
