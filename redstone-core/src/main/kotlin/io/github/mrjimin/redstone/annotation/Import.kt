package io.github.mrjimin.redstone.annotation

import kotlin.reflect.KClass

/** Registers classes that component scanning does not reach. */
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
annotation class Import(vararg val value: KClass<*>)
