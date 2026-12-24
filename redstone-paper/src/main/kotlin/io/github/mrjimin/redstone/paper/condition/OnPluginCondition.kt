package io.github.mrjimin.redstone.paper.condition

import io.github.mrjimin.redstone.context.Condition
import io.github.mrjimin.redstone.paper.annotation.ConditionalOnPlugin
import org.bukkit.Bukkit
import kotlin.reflect.KAnnotatedElement
import kotlin.reflect.full.findAnnotation

internal class OnPluginCondition : Condition {
    override fun matches(element: KAnnotatedElement): Boolean {
        val annotation = element.findAnnotation<ConditionalOnPlugin>() ?: return true
        return annotation.names.all(Bukkit.getPluginManager()::isPluginEnabled)
    }
}
