package io.github.mrjimin.redstone.intellij

import com.intellij.openapi.util.IconLoader
import javax.swing.Icon

object RedstoneIcons {
    val BEAN = load("bean")
    val INJECTED = load("injected")
    val HANDLER = load("handler")

    private fun load(name: String): Icon = IconLoader.getIcon("/icons/$name.svg", RedstoneIcons::class.java)
}
