package io.github.mrjimin.redstone.paper.command

import io.github.mrjimin.redstone.paper.annotation.CommandMapping
import io.github.mrjimin.redstone.paper.annotation.Range
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.bukkit.command.CommandSender
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals

private class Sample {
    @CommandMapping("add")
    fun add(sender: CommandSender, @Range(1, 5) count: Int) = sender.sendMessage("added $count")

    @CommandMapping("load")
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
            "sendMessage" -> output.add(arguments[0] as String).let { null }
            "getName" -> "tester"
            "hasPermission" -> true
            "hashCode" -> 1
            else -> null
        }
    } as CommandSender

    private val dispatcher = CommandDispatcher(
        "sample",
        RouteScanner(builtInTypes).scan(Sample()),
        DefaultCommandMessages,
        CoroutineScope(Dispatchers.Unconfined),
    )

    @Test
    fun validatesArguments() {
        dispatcher.execute(sender, listOf("add", "3"))
        dispatcher.execute(sender, listOf("add", "9"))

        assertEquals(listOf("added 3", "count must be between 1 and 5."), output)
    }

    @Test
    fun reportsErrorsOfSuspendFunctions() {
        dispatcher.execute(sender, listOf("load"))

        assertEquals(listOf("not found"), output)
    }
}
