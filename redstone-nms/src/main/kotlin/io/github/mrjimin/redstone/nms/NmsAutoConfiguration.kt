package io.github.mrjimin.redstone.nms

import io.github.mrjimin.redstone.annotation.AutoConfiguration
import io.github.mrjimin.redstone.annotation.ConditionalOnClass
import io.github.mrjimin.redstone.annotation.Import
import io.github.mrjimin.redstone.nms.adapter.NmsManager
import io.github.mrjimin.redstone.nms.menu.PacketMenuService
import io.github.mrjimin.redstone.nms.packet.PacketService
import io.github.mrjimin.redstone.nms.scoreboard.ScoreboardService

/** Turns on when the plugin runs on a real server, so tests with a mock server leave it out. */
@AutoConfiguration
@ConditionalOnClass("org.bukkit.craftbukkit.entity.CraftPlayer")
@Import(NmsManager::class, PacketMenuService::class, PacketService::class, ScoreboardService::class)
internal class NmsAutoConfiguration
