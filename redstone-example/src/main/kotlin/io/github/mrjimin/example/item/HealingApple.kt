package io.github.mrjimin.example.item

import io.github.mrjimin.redstone.paper.annotation.Cooldown
import io.github.mrjimin.redstone.paper.annotation.Item
import io.github.mrjimin.redstone.paper.annotation.OnUse
import io.github.mrjimin.redstone.paper.item.ItemTrigger
import io.github.mrjimin.redstone.paper.item.ItemUse
import io.github.mrjimin.redstone.paper.item.RedstoneItem
import org.bukkit.Material
import org.bukkit.entity.Player

@Item("healing_apple")
class HealingApple : RedstoneItem(Material.APPLE) {
    init {
        name("<red>회복 사과")
        lore("<gray>우클릭하면 체력을 모두 회복합니다")
    }

    @OnUse(ItemTrigger.RIGHT_CLICK)
    @Cooldown(30)
    fun heal(player: Player, use: ItemUse) {
        use.cancel()
        player.heal(20.0)
    }
}
