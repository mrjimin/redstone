package io.github.mrjimin.redstone.paper.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.github.mrjimin.redstone.paper.command.annotation.Command
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import org.bukkit.plugin.java.JavaPlugin

internal class CommandRegistrar(private val plugin: JavaPlugin) {

    fun register(components: List<Any>) {
        val types = builtInTypes + components.filterIsInstance<ArgumentType<*>>()
        val commands = components.mapNotNull { instance ->
            val info = instance.javaClass.getAnnotation(Command::class.java) ?: return@mapNotNull null
            info to CommandDispatcher(info.names.first(), scanRoutes(instance, types))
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