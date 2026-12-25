package io.github.mrjimin.redstone.paper.command

import io.github.mrjimin.redstone.paper.annotation.Permission
import io.github.mrjimin.redstone.paper.annotation.ReloadCommand
import org.bukkit.command.CommandSender
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.jvm.isAccessible

/** What a [ReloadCommand] runs. A failure is logged and told to the sender. */
internal class ReloadAction(
    private val reload: () -> Unit,
    private val reply: CommandReply,
    private val logger: Logger,
) {
    fun run(sender: CommandSender) {
        try {
            reload()
        } catch (e: Exception) {
            logger.log(Level.SEVERE, "Failed to reload", e)
            return reply.send(sender, "reload-failed", emptyMap())
        }
        reply.send(sender, "reloaded", emptyMap())
    }
}

/** The routes of the [ReloadCommand] of [controller], added to [routes]. */
internal fun withReloadRoutes(
    controller: Any,
    routes: List<CommandRoute>,
    pluginName: String,
    action: ReloadAction,
): List<CommandRoute> {
    val command = controller::class.findAnnotation<ReloadCommand>() ?: return routes
    val function = ReloadAction::run.apply { isAccessible = true }
    val permissions = listOfNotNull(
        controller::class.findAnnotation<Permission>()?.value,
        command.permission.ifEmpty { "${pluginName.lowercase()}.reload" },
    )

    return routes + command.value.toList().ifEmpty { listOf("reload") }.mapIndexed { index, name ->
        val path = name.split(" ").filter { it.isNotEmpty() }
        check(routes.none { it.path == path }) {
            "${controller::class.simpleName}: @ReloadCommand and @Execute both use '$name'"
        }
        CommandRoute(action, function, path, index == 0, permissions, CommandSender::class, emptyList(), 0, "")
    }
}
