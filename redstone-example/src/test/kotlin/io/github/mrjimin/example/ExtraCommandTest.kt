package io.github.mrjimin.example

import io.github.mrjimin.redstone.test.RedstoneTest
import io.github.mrjimin.redstone.test.TestServer
import kotlin.test.Test

@RedstoneTest(ExamplePlugin::class)
class ExtraCommandTest(private val server: TestServer) {
    @Test
    fun asksToConfirm() {
        val player = server.addPlayer("jimin")

        player.command("extra reset")
        player.assertMessage("한 번 더 입력")

        player.command("extra reset")
        player.assertMessage("초기화했어요")
    }

    @Test
    fun readsADuration() {
        val player = server.addPlayer("jimin")

        player.command("extra time 1m30s")

        player.assertMessage("90초")
    }
}
