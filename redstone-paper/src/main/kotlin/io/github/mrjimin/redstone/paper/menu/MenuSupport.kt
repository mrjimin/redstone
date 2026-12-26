package io.github.mrjimin.redstone.paper.menu

import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.beans.BeanPostProcessor
import io.github.mrjimin.redstone.event.EventBus
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.plugin.java.JavaPlugin
import java.util.concurrent.ConcurrentHashMap

internal class MenuSupport(
    private val plugin: JavaPlugin,
    val items: ItemRegistry,
    private val bukkitDispatcher: BukkitDispatcher,
    private val bus: EventBus,
    val packets: PacketScreens,
) : BeanPostProcessor {
    private var clicking = false
    private val packetViews = ConcurrentHashMap.newKeySet<MenuView>()

    fun open(view: MenuView) {
        if (bus.publish(MenuOpenEvent(view)).isCancelled) return
        view.redraw()
        view.show()
        if (view.isPacket) packetViews += view
        val interval = view.menu.refreshTicks
        if (interval > 0) refresh(view, interval)
    }

    fun click(view: MenuView, slot: Int, click: ClickType) {
        if (!bus.publish(MenuClickEvent(view, slot, click)).isCancelled) view.act(slot, click)
    }

    fun closed(view: MenuView) {
        packetViews -= view
        bus.publish(MenuCloseEvent(view))
    }

    private fun refresh(view: MenuView, interval: Long) {
        bukkitDispatcher.later(view.player, interval) {
            if (!view.isViewing) return@later
            view.tick += interval
            view.redraw()
            refresh(view, interval)
        }
    }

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
            view.clicked(event.rawSlot, event.click)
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
        packetViews.toList().forEach { it.close() }
        plugin.server.onlinePlayers
            .filter { it.openMenu != null }
            .forEach { it.closeInventory() }
    }
}
