package io.github.mrjimin.redstone.context

/**
 * Inject this to read the configuration files again, for example from a reload command.
 *
 * `var` properties of `@ConfigurationProperties` beans get the new values. `val` properties and
 * `@Value` parameters keep the values from startup. An invalid file leaves every value as it was.
 */
class Reloader internal constructor(private val action: () -> Unit) {
    fun reload() = action()
}
