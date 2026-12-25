package io.github.mrjimin.example.home

import io.github.mrjimin.redstone.paper.annotation.Lang
import org.bukkit.command.CommandSender

@Lang("home")
interface HomeLang {
    fun missing(to: CommandSender, name: String)
    fun added(to: CommandSender, name: String)
    fun full(to: CommandSender)
}
