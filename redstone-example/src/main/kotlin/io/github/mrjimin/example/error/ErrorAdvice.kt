package io.github.mrjimin.example.error

import io.github.mrjimin.redstone.annotation.Component
import io.github.mrjimin.redstone.paper.annotation.ExceptionHandler
import io.github.mrjimin.redstone.paper.error.ErrorContext
import io.github.mrjimin.redstone.paper.message.Messages
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

@Component
class ErrorAdvice(
    private val plugin: JavaPlugin,
    private val messages: Messages,
) {
    @ExceptionHandler
    fun unexpected(error: Exception, context: ErrorContext) {
        plugin.logger.log(Level.SEVERE, "Error in ${context.source}", error)
        context.sender?.let { messages.send(it, "error.unknown") }
    }
}
