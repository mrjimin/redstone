package io.github.mrjimin.redstone.paper.menu

import org.bukkit.event.inventory.InventoryType

/** `inventory_type`: the number of slots of each type. A chest takes its `size`. */
internal val MENU_SIZES = mapOf(
    "HOPPER" to 5,
    "DISPENSER" to 9,
    "DROPPER" to 9,
    "FURNACE" to 3,
    "BREWING" to 5,
    "BARREL" to 27,
    "SHULKER_BOX" to 27,
    "ENDER_CHEST" to 27,
)

internal class MenuType(val type: InventoryType?, val size: Int)

internal fun parseMenuType(name: String?, size: Int?): MenuType {
    val upper = name?.uppercase() ?: "CHEST"
    if (upper == "CHEST") {
        val slots = size ?: 27
        require(slots in 9..54 && slots % 9 == 0) { "size must be 9, 18, 27, 36, 45 or 54" }
        return MenuType(null, slots)
    }
    val slots = requireNotNull(MENU_SIZES[upper]) {
        "unknown inventory_type: $name. Use CHEST, ${MENU_SIZES.keys.joinToString()}"
    }
    require(size == null) { "size is only for CHEST" }
    return MenuType(InventoryType.valueOf(upper), slots)
}
