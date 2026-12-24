package io.github.mrjimin.redstone.paper.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.tree.LiteralCommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands

internal fun CommandHandler.toNode(label: String): LiteralCommandNode<CommandSourceStack> =
    Commands.literal(label)
        .requires { visible(it.sender) }
        .executes { context ->
            execute(context.source.sender, emptyList())
            1
        }
        .then(
            Commands.argument("args", StringArgumentType.greedyString())
                .suggests { context, builder ->
                    val input = builder.remaining
                    val offset = builder.createOffset(builder.start + input.lastIndexOf(' ') + 1)
                    suggest(context.source.sender, input.split(" ")).forEach { offset.suggest(it) }
                    offset.buildFuture()
                }
                .executes { context ->
                    val input = StringArgumentType.getString(context, "args")
                    execute(context.source.sender, input.trim().split(Regex(" +")))
                    1
                },
        )
        .build()