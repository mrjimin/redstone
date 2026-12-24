package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotations.Start
import io.github.mrjimin.redstone.annotations.Stop
import kotlin.test.Test
import kotlin.test.assertEquals

class LifecycleTest {

    class Log { val entries = mutableListOf<String>() }

    class Repo(private val log: Log) {
        @Start fun open() { log.entries += "repo open" }
        @Stop fun close() { log.entries += "repo close" }
    }

    class Service(val repo: Repo, private val log: Log) {
        @Start fun start() { log.entries += "service start" }
        @Stop fun stop() { log.entries += "service stop" }
    }

    @Test
    fun `만든 순서대로 시작하고 반대로 정리한다`() {
        val container = RedstoneContainer()
        val log = Log()
        container.registerInstance(log)

        container.get(Service::class)
        container.start()
        container.close { _, error -> throw error }

        assertEquals(
            listOf("repo open", "service start", "service stop", "repo close"),
            log.entries,
        )
    }
}