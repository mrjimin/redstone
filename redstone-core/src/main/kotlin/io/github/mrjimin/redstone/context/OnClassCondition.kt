package io.github.mrjimin.redstone.context

import io.github.mrjimin.redstone.annotation.ConditionalOnClass
import kotlin.reflect.KAnnotatedElement
import kotlin.reflect.full.findAnnotation

internal class OnClassCondition : Condition {
    override fun matches(context: ConditionContext, element: KAnnotatedElement): Boolean {
        val annotation = element.findAnnotation<ConditionalOnClass>() ?: return true
        return annotation.names.all { name ->
            runCatching { Class.forName(name, false, context.classLoader) }.isSuccess
        }
    }
}
