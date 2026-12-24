package io.github.mrjimin.redstone.paper.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import kotlinx.coroutines.CoroutineScope
import io.github.mrjimin.redstone.context.RedstoneContext
import io.github.mrjimin.redstone.paper.annotation.CommandController
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import org.bukkit.plugin.java.JavaPlugin

internal class CommandRegistrar(
    private val plugin: JavaPlugin,
    private val context: RedstoneContext,
    private val scope: CoroutineScope,
) {
    fun register(beans: List<Any>) {
        val scanner = RouteScanner(builtInTypes + beans.filterIsInstance<ArgumentType<*>>())
        val messages = context.getAll(CommandMessages::class).firstOrNull() ?: DefaultCommandMessages

        val commands = beans.mapNotNull { bean ->
            val info = bean.javaClass.getAnnotation(CommandController::class.java) ?: return@mapNotNull null
            info to CommandDispatcher(info.names.first(), scanner.scan(bean), messages, scope)
        }
        if (commands.isEmpty()) return

        plugin.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            commands.forEach { (info, dispatcher) ->
                val root = dispatcher.branch(Commands.literal(info.names.first()), emptyList()).build()
                event.registrar().register(root, info.description, info.names.drop(1))
            }
        }
    }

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
