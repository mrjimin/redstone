package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.beans.BeanPostProcessor
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.plugin.java.JavaPlugin

internal class MenuSupport(
    private val plugin: JavaPlugin,
    val items: ItemRegistry,
    private val bukkitDispatcher: BukkitDispatcher,
) : BeanPostProcessor {
    private var clicking = false

    override fun process(bean: Any) {
        if (bean is Menu) bean.support = this
    }

    fun later(player: Player, task: () -> Unit) = bukkitDispatcher.later(player, task)

    /** Opening or closing an inventory inside a click event has to wait for the next tick. */
    fun afterClick(player: Player, task: () -> Unit) {
        if (clicking) bukkitDispatcher.later(player, task) else task()
    }

    @Subscribe
    fun onClose(event: InventoryCloseEvent) {
        (event.view.topInventory.holder as? MenuView)?.closed()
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
