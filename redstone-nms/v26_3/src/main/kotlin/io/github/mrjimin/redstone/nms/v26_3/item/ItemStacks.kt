package io.github.mrjimin.redstone.nms.v26_3.item

import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.inventory.ItemStack
import net.minecraft.world.item.ItemStack as NmsStack

/** A copy for the server, empty for null. */
internal fun ItemStack?.toNms(): NmsStack = if (this == null) NmsStack.EMPTY else CraftItemStack.asNMSCopy(this)

internal fun NmsStack.toBukkit(): ItemStack = CraftItemStack.asBukkitCopy(this)
