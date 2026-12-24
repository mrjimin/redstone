package io.github.mrjimin.redstone.context

import io.github.mrjimin.redstone.annotation.ConditionalOnMissingBean
import kotlin.reflect.KAnnotatedElement
import kotlin.reflect.full.findAnnotation

internal class OnMissingBeanCondition : Condition {
    override fun matches(context: ConditionContext, element: KAnnotatedElement): Boolean {
        val annotation = element.findAnnotation<ConditionalOnMissingBean>() ?: return true
        return !context.hasBean(annotation.value.javaObjectType)
    }
}
