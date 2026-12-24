package io.github.mrjimin.redstone.annotation

import io.github.mrjimin.redstone.context.OnClassCondition

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Conditional(OnClassCondition::class)
annotation class ConditionalOnClass(vararg val names: String)
