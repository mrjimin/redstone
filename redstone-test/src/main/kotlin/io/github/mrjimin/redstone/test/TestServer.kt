package io.github.mrjimin.redstone.test

import io.github.mrjimin.redstone.paper.RedstonePlugin
import io.github.mrjimin.redstone.paper.message.LangProperties
import org.mockbukkit.mockbukkit.MockBukkit
import org.mockbukkit.mockbukkit.ServerMock
import org.mockbukkit.mockbukkit.entity.PlayerMock
import java.util.Locale
import java.util.UUID
import kotlin.reflect.KClass

/** A mock server running one plugin. [mock] and [plugin] give everything MockBukkit offers. */
class TestServer private constructor(
    val mock: ServerMock,
    val plugin: RedstonePlugin,
) : AutoCloseable {
    /** A joined player. The client language is the default language of the plugin unless [locale] is given. */
    fun addPlayer(name: String, locale: Locale? = null, op: Boolean = false): TestPlayer {
        val player = PlayerMock(mock, name, UUID.randomUUID())
        player.setLocale(locale ?: Locale.forLanguageTag(bean(LangProperties::class).default.replace('_', '-')))
        mock.addPlayer(player)
        // MockBukkit can only make a player an operator after it joined.
        player.isOp = op
        return TestPlayer(player, this)
    }

    /** Runs a command as the console and returns the messages it received. */
    fun console(line: String): List<String> {
        mock.dispatchCommand(mock.consoleSender, line.removePrefix("/"))
        tick()
        return generateSequence { mock.consoleSender.nextComponentMessage() }.map { it.plain() }.toList()
    }

    /** Runs the tasks of [seconds], 20 ticks each. */
    fun tickSeconds(seconds: Long) = tick(seconds * 20)

    fun <T : Any> bean(type: KClass<T>): T = plugin.getBean(type)

    inline fun <reified T : Any> bean(): T = bean(T::class)

    /** Runs scheduled tasks. */
    fun tick(ticks: Long = 1) {
        mock.scheduler.performTicks(ticks)
    }

    override fun close() {
        MockBukkit.unmock()
    }

    companion object {
        fun start(plugin: Class<out RedstonePlugin>): TestServer {
            val mock = MockBukkit.mock()
            try {
                val loaded = MockBukkit.load(plugin)
                if (!loaded.isEnabled) {
                    val cause = loaded.startupFailure
                    throw IllegalStateException("${plugin.simpleName} failed to start: $cause", cause)
                }
                return TestServer(mock, loaded)
            } catch (e: Throwable) {
                MockBukkit.unmock()
                throw e
            }
        }
    }
}
