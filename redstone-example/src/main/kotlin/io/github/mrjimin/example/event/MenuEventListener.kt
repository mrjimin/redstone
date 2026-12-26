package io.github.mrjimin.example.event

import io.github.mrjimin.redstone.paper.annotation.Listener
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.menu.MenuClickEvent
import net.kyori.adventure.text.Component

/** Shows the clicked slot, to see that the events of packet menus arrive. */
@Listener
class MenuEventListener {
    @Subscribe
    fun onClick(event: MenuClickEvent) {
        if (event.menu.packet) event.player.sendActionBar(Component.text("slot ${event.slot} · ${event.click}"))
    }
}
