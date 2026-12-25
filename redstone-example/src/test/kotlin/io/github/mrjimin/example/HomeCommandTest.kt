package io.github.mrjimin.example

import io.github.mrjimin.redstone.test.RedstoneTest
import io.github.mrjimin.redstone.test.TestServer
import kotlin.test.Test

@RedstoneTest(ExamplePlugin::class)
class HomeCommandTest(private val server: TestServer) {
    @Test
    fun addsAHome() {
        val player = server.addPlayer("jimin")

        player.command("redstone home add base")

        player.assertMessage("base 집을 추가했어요")
    }

    @Test
    fun answersPing() {
        val player = server.addPlayer("jimin")

        player.command("redstone ping 2")

        player.assertMessage("pong!")
    }
}
