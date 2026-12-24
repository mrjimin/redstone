package io.github.mrjimin.redstone.paper.condition

import io.github.mrjimin.redstone.context.Condition
import io.github.mrjimin.redstone.context.ConditionContext
import io.github.mrjimin.redstone.paper.annotation.PluginDepend
import org.bukkit.Bukkit
import kotlin.reflect.KAnnotatedElement
import kotlin.reflect.full.findAnnotation

internal class OnPluginCondition : Condition {
    override fun matches(context: ConditionContext, element: KAnnotatedElement): Boolean {
        val annotation = element.findAnnotation<PluginDepend>() ?: return true
        return annotation.value.all(Bukkit.getPluginManager()::isPluginEnabled)
    }
}
