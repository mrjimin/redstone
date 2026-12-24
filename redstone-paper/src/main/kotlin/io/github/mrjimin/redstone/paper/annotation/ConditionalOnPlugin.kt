package io.github.mrjimin.redstone.paper.annotation

import io.github.mrjimin.redstone.annotation.Conditional
import io.github.mrjimin.redstone.paper.condition.OnPluginCondition

/** Registers the bean only if all of these plugins are enabled. */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Conditional(OnPluginCondition::class)
annotation class ConditionalOnPlugin(vararg val names: String)
