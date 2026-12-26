package io.github.mrjimin.redstone.paper.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.github.mrjimin.redstone.context.RedstoneContext
import io.github.mrjimin.redstone.paper.annotation.Command
import io.github.mrjimin.redstone.paper.cooldown.Cooldowns
import io.github.mrjimin.redstone.paper.error.ErrorContext
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.menu.Menus
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.screen.Sidebars
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import kotlinx.coroutines.CoroutineScope
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import kotlin.coroutines.CoroutineContext

internal class CommandRegistrar(
    private val plugin: JavaPlugin,
    private val context: RedstoneContext,
    private val scope: CoroutineScope,
    private val onError: (Throwable, ErrorContext) -> Boolean,
    private val dispatcher: (CommandSender) -> CoroutineContext,
) {
    fun register(beans: List<Any>) {
        val types = builtInTypes + itemType(context.get(ItemRegistry::class)) + beans.filterIsInstance<ArgumentType<*>>()
        val scanner = RouteScanner(types)
        val messages = context.get(Messages::class)
        val reply = CommandReply { sender, key, values -> messages.send(sender, "redstone.command.$key", values) }

        val reload = ReloadAction(context::reload, reply, plugin.logger)

        val commands = beans.mapNotNull { bean ->
            val info = bean.javaClass.getAnnotation(Command::class.java) ?: return@mapNotNull null
            val routes = withReloadRoutes(bean, scanner.scan(bean), plugin.name, reload)
            info to CommandDispatcher(
                info.value.first(), routes, reply, scope, onError = onError, describe = messages::describe, dispatcher = dispatcher,
                cooldowns = context.get(Cooldowns::class).store,
            )
        }
        val menus = context.get(Menus::class)
        val menuCommands = menus.commands()
        val sidebars = context.get(Sidebars::class)
        val sidebarCommands = sidebars.commands()
        if (commands.isEmpty() && menuCommands.isEmpty() && sidebarCommands.isEmpty()) return

        plugin.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            commands.forEach { (info, dispatcher) ->
                val root = dispatcher.branch(Commands.literal(info.value.first()), emptyList()).build()
                event.registrar().register(root, messages.describe(null, info.description), info.value.drop(1))
            }
            menuCommands.forEach { (name, id) -> event.registrar().register(menuCommand(menus, name, id), "", emptyList()) }
            sidebarCommands.forEach { name -> event.registrar().register(sidebarCommand(sidebars, name), "", emptyList()) }
        }
    }

    /** The `open_command` of a YAML menu. A new name needs a restart. */
    private fun menuCommand(menus: Menus, name: String, id: String) = Commands.literal(name)
        .executes { command ->
            val sender = command.source.sender
            if (sender is Player && id in menus.ids) menus.open(sender, id)
            1
        }
        .build()

    /** The `toggle_command` of a YAML sidebar. */
    private fun sidebarCommand(sidebars: Sidebars, name: String) = Commands.literal(name)
        .executes { command ->
            val sender = command.source.sender
            if (sender is Player) {
                val key = if (sidebars.toggle(sender)) "redstone.sidebar.shown" else "redstone.sidebar.hidden"
                context.get(Messages::class).send(sender, key)
            }
            1
        }
        .build()

    private fun CommandDispatcher.branch(
        node: LiteralArgumentBuilder<CommandSourceStack>,
        path: List<String>,
    ): LiteralArgumentBuilder<CommandSourceStack> {
        node.requires { visible(it.sender, path) }
            .executes { context ->
                execute(context.source.sender, path)
                1
            }
        children(path).forEach { word ->
            node.then(branch(Commands.literal(word), path + word))
        }
        hint(path)?.let { node.then(arguments(it, path)) }
        return node
    }

    private fun CommandDispatcher.arguments(name: String, path: List<String>) =
        Commands.argument(name, StringArgumentType.greedyString())
            .suggests { context, builder ->
                val input = builder.remaining
                val offset = builder.createOffset(builder.start + input.lastIndexOf(' ') + 1)
                suggest(context.source.sender, path + input.split(" ")).forEach { offset.suggest(it) }
                offset.buildFuture()
            }
            .executes { context ->
                val input = StringArgumentType.getString(context, name)
                execute(context.source.sender, path + input.trim().split(Regex(" +")))
                1
            }
}
