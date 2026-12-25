package io.github.mrjimin.redstone.paper.annotation

import io.github.mrjimin.redstone.annotation.Component

/**
 * A command. The first name is the label, the rest are aliases.
 * A [description] may be a key of the language files.
 */
@Component
@Target(AnnotationTarget.CLASS)
annotation class Command(vararg val value: String, val description: String = "")
