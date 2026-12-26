package io.github.mrjimin.redstone.nms

import org.bukkit.event.inventory.InventoryType

/** The windows a packet menu can open. */
enum class WindowType {
    GENERIC_9X1, GENERIC_9X2, GENERIC_9X3, GENERIC_9X4, GENERIC_9X5, GENERIC_9X6,
    GENERIC_3X3, HOPPER, FURNACE, BREWING_STAND, SHULKER_BOX;

    companion object {
        /** [type] is null for a chest of [size] slots. */
        fun of(type: InventoryType?, size: Int): WindowType = when (type?.name) {
            null, "CHEST", "BARREL", "ENDER_CHEST" -> entries[(size / 9).coerceIn(1, 6) - 1]
            "DISPENSER", "DROPPER" -> GENERIC_3X3
            "HOPPER" -> HOPPER
            "FURNACE" -> FURNACE
            "BREWING" -> BREWING_STAND
            "SHULKER_BOX" -> SHULKER_BOX
            else -> throw IllegalArgumentException("Packet menus cannot be a $type")
        }
    }
}
