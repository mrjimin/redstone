package io.github.mrjimin.redstone.beans

internal class BeanDefinition(
    val name: String,
    val type: Class<*>,
    val primary: Boolean = false,
    val order: Int = Int.MAX_VALUE,
    val external: Boolean = false,
    val factory: () -> Any,
) {
    var instance: Any? = null
}
