package io.github.mrjimin.redstone.context

import kotlin.reflect.KAnnotatedElement

/** Decides whether an annotated class or @Bean function is registered. Needs a no-argument constructor. */
fun interface Condition {
    fun matches(context: ConditionContext, element: KAnnotatedElement): Boolean
}
