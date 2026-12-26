package io.github.mrjimin.example.script

import io.github.mrjimin.redstone.paper.annotation.ScriptAction
import io.github.mrjimin.redstone.paper.script.RedstoneAction
import io.github.mrjimin.redstone.paper.script.ScriptContext

/** `[heal] 6` in items.yml and in menus. */
@ScriptAction("heal")
class HealAction : RedstoneAction {
    override suspend fun run(context: ScriptContext, argument: String): Boolean {
        context.player.heal(argument.toDouble())
        return true
    }
}
