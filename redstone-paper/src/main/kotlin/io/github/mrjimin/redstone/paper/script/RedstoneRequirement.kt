package io.github.mrjimin.redstone.paper.script

/** A requirement of a YAML script, such as `vip: gold`. Add `@ScriptRequirement("vip")`. */
fun interface RedstoneRequirement {
    fun test(context: ScriptContext, argument: String): Boolean
}
