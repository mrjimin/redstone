package io.github.mrjimin.redstone.paper.script

/** One line such as `!permission: shop.vip`. */
internal data class Step(val name: String, val argument: String, val negated: Boolean)

internal fun parseStep(line: String): Step {
    val head = line.substringBefore(':').trim()
    val name = head.removePrefix("!").trim()
    require(name.isNotEmpty()) { "'$line' has no name" }
    return Step(name, line.substringAfter(':', "").trim(), head.startsWith("!"))
}

internal class CompiledRequirement(val test: (ScriptContext) -> Boolean)

/** [check] is tested together with the requirements, before the first action of the script runs. */
internal class CompiledAction(
    val check: ((ScriptContext) -> Boolean)? = null,
    val run: suspend (ScriptContext) -> Boolean,
)

internal class Script(
    val requirements: List<CompiledRequirement>,
    val actions: List<CompiledAction>,
    val deny: List<CompiledAction>,
    val cooldown: Long,
    val cancels: Boolean,
) {
    fun allows(context: ScriptContext): Boolean =
        requirements.all { it.test(context) } && actions.all { it.check?.invoke(context) != false }
}
