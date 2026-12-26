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

/** Windows that only packet menus can show. */
internal val PACKET_MENU_SIZES = mapOf(
    "ANVIL" to 3,
    "BEACON" to 1,
    "BLAST_FURNACE" to 3,
    "SMOKER" to 3,
    "WORKBENCH" to 10,
    "ENCHANTING" to 2,
    "GRINDSTONE" to 3,
    "CARTOGRAPHY" to 3,
    "LOOM" to 4,
    "SMITHING" to 4,
    "STONECUTTER" to 2,
    "MERCHANT" to 3,
)

internal class MenuType(val type: InventoryType?, val size: Int)

internal fun parseMenuType(name: String?, size: Int?, packet: Boolean = false): MenuType {
    val upper = name?.uppercase() ?: "CHEST"
    if (upper == "CHEST") {
        val slots = size ?: 27
        require(slots in 9..54 && slots % 9 == 0) { "size must be 9, 18, 27, 36, 45 or 54" }
        return MenuType(null, slots)
    }
    require(packet || upper !in PACKET_MENU_SIZES) { "inventory_type $upper needs packet: true" }
    val slots = requireNotNull(MENU_SIZES[upper] ?: PACKET_MENU_SIZES[upper]) {
        "unknown inventory_type: $name. Use CHEST, ${(MENU_SIZES.keys + PACKET_MENU_SIZES.keys).joinToString()}"
    }
    require(size == null) { "size is only for CHEST" }
    return MenuType(InventoryType.valueOf(upper), slots)
}
