package io.github.mrjimin.example.extra

import io.github.mrjimin.redstone.annotation.Component
import io.github.mrjimin.redstone.paper.annotation.Placeholder
import org.bukkit.entity.Player

@Component
class ExamplePlaceholders {
    /** `%redstoneexample_health%` */
    @Placeholder("health")
    fun health(player: Player) = player.health.toInt()
}
