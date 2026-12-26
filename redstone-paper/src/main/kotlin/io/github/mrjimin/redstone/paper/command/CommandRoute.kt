package io.github.mrjimin.redstone.paper.command

import io.github.mrjimin.redstone.paper.annotation.Greedy
import io.github.mrjimin.redstone.paper.annotation.Range
import org.bukkit.command.CommandSender
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation

internal class Argument(
    val parameter: KParameter,
    val name: String,
    val type: ArgumentType<*>,
    val suggestions: (CommandSender) -> List<String>,
) {
    val greedy = parameter.hasAnnotation<Greedy>()
    val range = parameter.findAnnotation<Range>()
}

internal class CommandRoute(
    val instance: Any,
    val function: KFunction<*>,
    val path: List<String>,
    val primary: Boolean,
    val permissions: List<String>,
    val senderType: KClass<*>,
    val arguments: List<Argument>,
    val cooldown: Int,
    val description: String,
    val confirm: Int = 0,
)
