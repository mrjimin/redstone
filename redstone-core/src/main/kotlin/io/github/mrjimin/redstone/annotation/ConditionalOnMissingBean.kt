package io.github.mrjimin.redstone.annotation

import io.github.mrjimin.redstone.context.OnMissingBeanCondition
import kotlin.reflect.KClass

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Conditional(OnMissingBeanCondition::class)
annotation class ConditionalOnMissingBean(val value: KClass<*>)
