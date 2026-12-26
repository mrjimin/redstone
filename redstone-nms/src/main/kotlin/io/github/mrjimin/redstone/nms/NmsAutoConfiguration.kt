package io.github.mrjimin.redstone.nms

import io.github.mrjimin.redstone.annotation.AutoConfiguration
import io.github.mrjimin.redstone.annotation.ConditionalOnClass
import io.github.mrjimin.redstone.annotation.Import

/** Turns on when the plugin runs on a real server, so tests with a mock server leave it out. */
@AutoConfiguration
@ConditionalOnClass("org.bukkit.craftbukkit.entity.CraftPlayer")
@Import(NmsManager::class, PacketMenuService::class, PacketService::class)
internal class NmsAutoConfiguration
