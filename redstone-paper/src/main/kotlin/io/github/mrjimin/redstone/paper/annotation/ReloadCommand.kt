package io.github.mrjimin.redstone.paper.annotation

/**
 * Adds sub commands to a [Command] that read application.yml and the language files again.
 *
 * [value] is `"reload"` when empty. The [permission] is `<plugin name>.reload` when empty, which only
 * operators have unless the plugin declares otherwise.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ReloadCommand(vararg val value: String, val permission: String = "")
