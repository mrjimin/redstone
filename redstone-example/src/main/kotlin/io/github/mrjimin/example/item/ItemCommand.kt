package io.github.mrjimin.example.item

import io.github.mrjimin.redstone.paper.annotation.Command
import io.github.mrjimin.redstone.paper.annotation.Execute
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.item.RedstoneItem
import org.bukkit.entity.Player

@Command("items")
class ItemCommand(private val items: ItemRegistry) {
    @Execute("get")
    fun get(player: Player, item: RedstoneItem) = items.give(player, item)
}
