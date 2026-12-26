package io.github.mrjimin.redstone.paper.placeholder

import io.github.mrjimin.redstone.paper.annotation.Placeholder
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.lang.reflect.InvocationTargetException
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.isAccessible

/** The [Placeholder] functions of the beans. */
internal class Placeholders(beans: List<Any>) {
    private class Entry(val bean: Any, val function: KFunction<*>, val types: List<KClass<*>>)

    private val entries = HashMap<String, Entry>()

    val isEmpty: Boolean get() = entries.isEmpty()

    init {
        beans.forEach { bean ->
            bean::class.memberFunctions.forEach { function ->
                val info = function.findAnnotation<Placeholder>() ?: return@forEach
                val name = "${bean::class.simpleName}.${function.name}"
                val types = function.valueParameters.map { it.type.classifier as KClass<*> }
                val viewer = types.firstOrNull() == Player::class || types.firstOrNull() == OfflinePlayer::class
                val rest = types.drop(if (viewer) 1 else 0)
                require(!function.isSuspend && (rest.isEmpty() || rest == listOf(String::class))) {
                    "$name: a @Placeholder can take a player and then a String, and cannot be suspend"
                }
                function.isAccessible = true
                require(entries.put(info.name.lowercase(), Entry(bean, function, types)) == null) {
                    "$name: the placeholder ${info.name} already exists"
                }
            }
        }
    }

    /** The value of `%<plugin>_<params>%`, or null when there is no such placeholder. */
    fun resolve(player: OfflinePlayer?, params: String): String? {
        val lower = params.lowercase()
        val name = entries.keys
            .filter { lower == it || (lower.startsWith("${it}_") && String::class in entries.getValue(it).types) }
            .maxByOrNull { it.length }
            ?: return null
        val entry = entries.getValue(name)
        val argument = params.drop(name.length + 1)

        val arguments = entry.types.map { type ->
            when (type) {
                String::class -> argument
                Player::class -> player as? Player ?: return ""
                else -> player ?: return ""
            }
        }
        return try {
            entry.function.call(entry.bean, *arguments.toTypedArray())?.toString().orEmpty()
        } catch (e: InvocationTargetException) {
            throw e.targetException
        }
    }
}
