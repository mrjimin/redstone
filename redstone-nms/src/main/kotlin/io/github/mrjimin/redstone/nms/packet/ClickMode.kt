package io.github.mrjimin.redstone.nms.packet

import org.bukkit.event.inventory.ClickType

/** How a client clicked, as its packet says. */
enum class ClickMode {
    PICKUP, QUICK_MOVE, SWAP, CLONE, THROW, DRAG, PICKUP_ALL;

    /** Null for dragging and collecting, which menus ignore. */
    fun clickType(button: Int): ClickType? = when (this) {
        PICKUP -> if (button == 0) ClickType.LEFT else ClickType.RIGHT
        QUICK_MOVE -> if (button == 0) ClickType.SHIFT_LEFT else ClickType.SHIFT_RIGHT
        SWAP -> if (button == OFFHAND_BUTTON) ClickType.SWAP_OFFHAND else ClickType.NUMBER_KEY
        CLONE -> ClickType.MIDDLE
        THROW -> if (button == 0) ClickType.DROP else ClickType.CONTROL_DROP
        DRAG, PICKUP_ALL -> null
    }

    companion object {
        const val OFFHAND_BUTTON = 40
    }
}
