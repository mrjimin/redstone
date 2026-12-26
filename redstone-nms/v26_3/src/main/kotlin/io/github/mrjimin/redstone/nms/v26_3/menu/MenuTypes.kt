package io.github.mrjimin.redstone.nms.v26_3.menu

import io.github.mrjimin.redstone.nms.menu.WindowType
import net.minecraft.world.inventory.MenuType

internal fun WindowType.menuType(): MenuType<*> = when (this) {
    WindowType.GENERIC_9X1 -> MenuType.GENERIC_9x1
    WindowType.GENERIC_9X2 -> MenuType.GENERIC_9x2
    WindowType.GENERIC_9X3 -> MenuType.GENERIC_9x3
    WindowType.GENERIC_9X4 -> MenuType.GENERIC_9x4
    WindowType.GENERIC_9X5 -> MenuType.GENERIC_9x5
    WindowType.GENERIC_9X6 -> MenuType.GENERIC_9x6
    WindowType.GENERIC_3X3 -> MenuType.GENERIC_3x3
    WindowType.HOPPER -> MenuType.HOPPER
    WindowType.SHULKER_BOX -> MenuType.SHULKER_BOX
    WindowType.FURNACE -> MenuType.FURNACE
    WindowType.BLAST_FURNACE -> MenuType.BLAST_FURNACE
    WindowType.SMOKER -> MenuType.SMOKER
    WindowType.BREWING_STAND -> MenuType.BREWING_STAND
    WindowType.ANVIL -> MenuType.ANVIL
    WindowType.BEACON -> MenuType.BEACON
    WindowType.CRAFTING -> MenuType.CRAFTING
    WindowType.ENCHANTMENT -> MenuType.ENCHANTMENT
    WindowType.GRINDSTONE -> MenuType.GRINDSTONE
    WindowType.CARTOGRAPHY_TABLE -> MenuType.CARTOGRAPHY_TABLE
    WindowType.LOOM -> MenuType.LOOM
    WindowType.SMITHING -> MenuType.SMITHING
    WindowType.STONECUTTER -> MenuType.STONECUTTER
    WindowType.MERCHANT -> MenuType.MERCHANT
}
