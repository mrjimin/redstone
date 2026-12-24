package io.github.mrjimin.redstone.context

/** Beans that implement this are told after [Reloader.reload] has read the files again. */
fun interface Reloadable {
    fun onReload()
}
