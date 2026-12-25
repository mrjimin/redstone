package io.github.mrjimin.example.error

import io.github.mrjimin.redstone.paper.annotation.Lang
import org.bukkit.command.CommandSender

@Lang("error")
interface ErrorLang {
    fun unknown(to: CommandSender)
}
