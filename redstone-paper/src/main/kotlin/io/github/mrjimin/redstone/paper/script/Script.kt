package io.github.mrjimin.redstone.paper.script

/** A line such as `!permission: shop.vip` or `[message] Hello`. */
internal data class Step(val name: String, val argument: String, val negated: Boolean = false)

private val action = Regex("\\[([a-z0-9_-]+)](.*)", RegexOption.DOT_MATCHES_ALL)

internal fun parseAction(line: String): Step {
    val (name, argument) = requireNotNull(action.matchEntire(line.trim())) {
        "'$line' should look like \"[message] Hello\""
    }.destructured
    return Step(name, argument.trim())
}

internal fun parseRequirement(line: String): Step {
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
