package io.github.mrjimin.redstone.paper.annotation

import io.github.mrjimin.redstone.annotation.Component

/** Names a [io.github.mrjimin.redstone.paper.script.RedstoneAction] for use in YAML scripts. */
@Component
@Target(AnnotationTarget.CLASS)
annotation class ScriptAction(val name: String)
