package io.github.mrjimin.redstone.paper.message

import io.github.mrjimin.redstone.RedstoneException
import io.github.mrjimin.redstone.paper.annotation.ActionBar
import io.github.mrjimin.redstone.paper.annotation.Bossbar
import io.github.mrjimin.redstone.paper.annotation.Lang
import io.github.mrjimin.redstone.paper.annotation.Title
import io.github.mrjimin.redstone.paper.screen.Screens
import net.kyori.adventure.text.Component
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.kotlinFunction

/** Implements a [Lang] interface. */
internal class LangProxy(
    type: Class<*>,
    private val messages: () -> Messages,
    private val screens: () -> Screens,
) : InvocationHandler {
    private enum class Result { SEND, COMPONENT, LINES }
    private class Text(
        val key: String,
        val names: List<String>,
        val viewer: Boolean,
        val result: Result,
        val method: Method,
    )

    private val texts: Map<Method, Text>
    val instance: Any
    val keys: List<String> get() = texts.values.map { it.key }

    init {
        if (!type.isInterface) throw RedstoneException("@Lang is for interfaces: ${type.name}")
        val prefix = type.getAnnotation(Lang::class.java).prefix
        texts = type.methods.filterNot { it.isDefault || it.isSynthetic }.associateWith { method ->
            val viewer = method.parameterTypes.firstOrNull()?.let(CommandSender::class.java::isAssignableFrom) == true
            val result = when {
                method.returnType == Void.TYPE -> Result.SEND
                method.returnType == Component::class.java -> Result.COMPONENT
                method.returnType == List::class.java &&
                    method.kotlinFunction?.returnType?.arguments?.first()?.type?.classifier == Component::class -> Result.LINES
                else -> throw RedstoneException(
                    "${type.simpleName}.${method.name} must return Component, List<Component> or nothing",
                )
            }
            if (result == Result.SEND && !viewer) {
                throw RedstoneException("${type.simpleName}.${method.name} needs a CommandSender as its first parameter")
            }
            if (method.parameterTypes.any(Component::class.java::isAssignableFrom)) {
                throw RedstoneException("${type.simpleName}.${method.name}: placeholders cannot be a Component")
            }
            val names = method.kotlinFunction?.valueParameters?.map { it.name.orEmpty() }
                ?: method.parameters.map { it.name }
            Text(if (prefix.isEmpty()) method.name else "$prefix.${method.name}", names, viewer, result, method)
        }
        instance = Proxy.newProxyInstance(type.classLoader, arrayOf(type), this)
    }

    override fun invoke(proxy: Any, method: Method, args: Array<out Any?>?): Any? {
        val arguments = args?.toList().orEmpty()
        val text = texts[method] ?: return when {
            method.isDefault -> InvocationHandler.invokeDefault(proxy, method, *arguments.toTypedArray())
            method.name == "equals" -> proxy === arguments[0]
            method.name == "hashCode" -> System.identityHashCode(proxy)
            else -> "Lang(${method.declaringClass.simpleName})"
        }

        val viewer = if (text.viewer) arguments[0] as CommandSender? else null
        val skip = if (text.viewer) 1 else 0
        val values = text.names.zip(arguments).drop(skip).toMap()
        return when (text.result) {
            Result.COMPONENT -> messages().get(viewer, text.key, values)
            Result.LINES -> messages().lines(viewer, text.key, values)
            Result.SEND -> {
                viewer?.let { show(it, text, values) }
                null
            }
        }
    }

    /** In the chat, unless the function says where else. The console always reads the chat. */
    private fun show(viewer: CommandSender, text: Text, values: Map<String, Any?>) {
        val actionBar = text.method.getAnnotation(ActionBar::class.java)
        val title = text.method.getAnnotation(Title::class.java)
        val bossbar = text.method.getAnnotation(Bossbar::class.java)
        if (viewer !is Player || (actionBar == null && title == null && bossbar == null)) {
            return messages().send(viewer, text.key, values)
        }

        val lines = messages().lines(viewer, text.key, values)
        if (actionBar != null) screens().actionBar(viewer, lines.first())
        if (bossbar != null) screens().bossBar(viewer, lines.first(), bossbar.seconds, bossbar.color)
        if (title != null) {
            val subtitle = lines.getOrElse(1) { Component.empty() }
            screens().title(viewer, lines.first(), subtitle, title.fadeIn, title.stay, title.fadeOut)
        }
    }
}
