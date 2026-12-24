package io.github.mrjimin.redstone.context

/** What a [Condition] can look at. */
interface ConditionContext {
    val environment: Environment
    val classLoader: ClassLoader

    fun hasBean(type: Class<*>): Boolean
}
