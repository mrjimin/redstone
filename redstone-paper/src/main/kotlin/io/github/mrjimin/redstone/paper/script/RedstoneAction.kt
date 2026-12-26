package io.github.mrjimin.redstone.paper.script

/** An action of a YAML script, such as `[heal] 4`. Add `@ScriptAction("heal")`. */
fun interface RedstoneAction {
    /** False stops the script and runs its `deny` actions. */
    suspend fun run(context: ScriptContext, argument: String): Boolean
}
