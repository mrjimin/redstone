package io.github.mrjimin.redstone.beans

/** Extension point that sees every bean after construction and before @PostConstruct. */
fun interface BeanPostProcessor {
    fun process(bean: Any)
}
