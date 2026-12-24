package io.github.mrjimin.redstone.database.column

import org.bukkit.inventory.ItemStack
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.statements.api.ExposedBlob

/** An item with all of its data. */
fun Table.itemStack(name: String): Column<ItemStack> =
    blob(name).transform(
        wrap = { ItemStack.deserializeBytes(it.bytes) },
        unwrap = { ExposedBlob(it.serializeAsBytes()) },
    )

/** Contents of an inventory. Empty slots keep their position. */
fun Table.itemStacks(name: String): Column<List<ItemStack>> =
    blob(name).transform(
        wrap = { ItemStack.deserializeItemsFromBytes(it.bytes).toList() },
        unwrap = { ExposedBlob(ItemStack.serializeItemsAsBytes(it)) },
    )
