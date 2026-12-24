package io.github.mrjimin.redstone.context

import io.github.mrjimin.redstone.annotation.ConditionalOnProperty
import kotlin.reflect.KAnnotatedElement
import kotlin.reflect.full.findAnnotation

internal class OnPropertyCondition : Condition {
    override fun matches(context: ConditionContext, element: KAnnotatedElement): Boolean {
        val annotation = element.findAnnotation<ConditionalOnProperty>() ?: return true
        val value = context.environment[annotation.name] ?: return annotation.matchIfMissing
        return if (annotation.havingValue.isEmpty()) value != false else value.toString() == annotation.havingValue
    }
}
