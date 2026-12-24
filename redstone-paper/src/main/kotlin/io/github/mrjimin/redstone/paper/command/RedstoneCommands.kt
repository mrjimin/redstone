package io.github.mrjimin.redstone.paper.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.tree.LiteralCommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands

internal fun CommandHandler.toNode(label: String): LiteralCommandNode<CommandSourceStack> =
    branch(Commands.literal(label), emptyList()).build()

private fun CommandHandler.branch(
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

private fun CommandHandler.arguments(name: String, path: List<String>) =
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