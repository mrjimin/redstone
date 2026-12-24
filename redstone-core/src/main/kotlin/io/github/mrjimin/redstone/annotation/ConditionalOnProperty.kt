package io.github.mrjimin.redstone.annotation

import io.github.mrjimin.redstone.context.OnPropertyCondition

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Conditional(OnPropertyCondition::class)
annotation class ConditionalOnProperty(
    val name: String,
    val havingValue: String = "",
    val matchIfMissing: Boolean = false,
)
