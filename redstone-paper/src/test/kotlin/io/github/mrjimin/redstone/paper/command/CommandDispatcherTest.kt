package io.github.mrjimin.redstone.paper.command

import io.github.mrjimin.redstone.paper.annotation.Confirm
import io.github.mrjimin.redstone.paper.annotation.Execute
import io.github.mrjimin.redstone.paper.annotation.Range
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.command.CommandSender
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals

private class Sample {
    @Execute("add")
    fun add(sender: CommandSender, @Range(1, 5) count: Int) = sender.sendMessage("added $count")

    @Execute("delete")
    @Confirm(5)
    fun delete(sender: CommandSender, name: String) = sender.sendMessage("deleted $name")

    @Execute("load")
    suspend fun load(sender: CommandSender) {
        throw CommandException("not found")
    }
}

class CommandDispatcherTest {
    private val output = mutableListOf<String>()
    private val sender = Proxy.newProxyInstance(
        CommandSender::class.java.classLoader,
        arrayOf(CommandSender::class.java),
    ) { _, method, arguments ->
        when (method.name) {
            "sendMessage" -> output.add(
                (arguments[0] as? Component)?.let(PlainTextComponentSerializer.plainText()::serialize)
                    ?: arguments[0] as String,
            ).let { null }
            "getName" -> "tester"
            "hasPermission" -> true
            "hashCode" -> 1
            else -> null
        }
    } as CommandSender

    private val dispatcher = CommandDispatcher(
        "sample",
        RouteScanner(builtInTypes).scan(Sample()),
        CommandReply { _, key, values -> output.add("$key $values") },
        CoroutineScope(Dispatchers.Unconfined),
    )

    @Test
    fun validatesArguments() {
        dispatcher.execute(sender, listOf("add", "3"))
        dispatcher.execute(sender, listOf("add", "9"))

        assertEquals(listOf("added 3", "out-of-range {name=count, min=1, max=5}"), output)
    }

    @Test
    fun reportsErrorsOfSuspendFunctions() {
        dispatcher.execute(sender, listOf("load"))

        assertEquals(listOf("not found"), output)
    }

    @Test
    fun runsConfirmedCommandsOnTheSecondTime() {
        dispatcher.execute(sender, listOf("delete", "a"))
        dispatcher.execute(sender, listOf("delete", "b"))
        dispatcher.execute(sender, listOf("delete", "b"))

        assertEquals(listOf("confirm {seconds=5}", "confirm {seconds=5}", "deleted b"), output)
    }
}
