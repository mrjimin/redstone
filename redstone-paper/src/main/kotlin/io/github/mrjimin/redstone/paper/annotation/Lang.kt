package io.github.mrjimin.redstone.paper.annotation

/**
 * Makes an interface the typed access to the texts under [prefix] in `lang/<locale>.yml`.
 *
 * The function name is the key and parameter names are the `{placeholders}`. A first parameter that
 * is a `CommandSender` chooses the language and the PlaceholderAPI player. A function returning
 * nothing sends the text to it, a function returning `Component` gives the text back, and one
 * returning `List<Component>` gives a component for each line of a YAML list.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Lang(val prefix: String = "")
