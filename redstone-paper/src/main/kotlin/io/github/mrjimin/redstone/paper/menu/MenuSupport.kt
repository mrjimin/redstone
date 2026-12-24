package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.beans.BeanPostProcessor
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.plugin.java.JavaPlugin

internal class MenuSupport(private val plugin: JavaPlugin) : BeanPostProcessor {
    private var clicking = false

    override fun process(bean: Any) {
        if (bean is Menu) bean.support = this
    }

    /** Opening or closing an inventory inside a click event has to wait for the next tick. */
    fun afterClick(task: () -> Unit) {
        if (clicking) plugin.server.scheduler.runTask(plugin, Runnable { task() }) else task()
    }

    @Subscribe
    fun onClick(event: InventoryClickEvent) {
        val view = event.view.topInventory.holder as? MenuView ?: return
        event.isCancelled = true
        if (event.whoClicked != view.player || event.rawSlot !in 0 until view.getInventory().size) return

        clicking = true
        try {
            view.click(event.rawSlot, event.click)
        } finally {
            clicking = false
        }
    }

    @Subscribe
    fun onDrag(event: InventoryDragEvent) {
        if (event.view.topInventory.holder is MenuView) event.isCancelled = true
    }

    /** Without the listener the items could be taken, so menus close with the plugin. */
    @PreDestroy
    fun closeAll() {
        plugin.server.onlinePlayers
            .filter { it.openInventory.topInventory.holder is MenuView }
            .forEach { it.closeInventory() }
    }
}
