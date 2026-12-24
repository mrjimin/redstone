package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.config.ConfigSource
import io.github.mrjimin.redstone.context.RedstoneContext
import kotlin.test.Test
import kotlin.test.assertEquals

class JavaSupportTest {
    @Test
    fun createsJavaBeansAndRecords() {
        val config = mapOf("java" to mapOf("greeting" to "hi", "times" to 2, "names" to listOf("a")))
        val context = RedstoneContext(ConfigSource { config })
        context.register(JavaProperties::class, JavaService::class)
        context.refresh()

        assertEquals("hihi!!a", context.get<JavaService>().greet())
    }
}
