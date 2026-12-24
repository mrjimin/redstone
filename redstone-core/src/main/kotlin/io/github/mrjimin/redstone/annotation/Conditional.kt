package io.github.mrjimin.redstone.annotation

import io.github.mrjimin.redstone.context.Condition
import kotlin.reflect.KClass

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
annotation class Conditional(val value: KClass<out Condition>)
