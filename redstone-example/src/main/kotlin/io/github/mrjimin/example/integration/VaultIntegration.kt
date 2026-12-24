package io.github.mrjimin.example.integration

import io.github.mrjimin.redstone.annotation.Component
import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.paper.annotation.PluginDepend
import org.bukkit.plugin.java.JavaPlugin

@Component
@PluginDepend("Vault")
class VaultIntegration(private val plugin: JavaPlugin) {
    @PostConstruct
    fun hook() = plugin.logger.info("Vault found.")
}
