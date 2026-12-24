package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotation.ConfigurationProperties
import io.github.mrjimin.redstone.config.ConfigSource
import io.github.mrjimin.redstone.context.RedstoneContext
import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.context.Reloader
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@ConfigurationProperties(prefix = "shop")
data class ShopSettings(var price: Int = 0, val name: String = "")

class Counter : Reloadable {
    var reloads = 0
    override fun onReload() {
        reloads++
    }
}

class ReloadTest {
    private var shop: Map<String, Any?> = mapOf("price" to 1, "name" to "first")
    private val context = RedstoneContext(ConfigSource { mapOf("shop" to shop) }).apply {
        register(ShopSettings::class, Counter::class)
        refresh()
    }

    @Test
    fun `var properties follow the file and val properties stay`() {
        val settings = context.get<ShopSettings>()
        shop = mapOf("price" to 2, "name" to "second")

        context.get<Reloader>().reload()

        assertEquals(2, settings.price)
        assertEquals("first", settings.name)
        assertEquals(1, context.get<Counter>().reloads)
    }

    @Test
    fun `a bad value changes nothing`() {
        shop = mapOf("price" to "a lot")

        assertFailsWith<RedstoneException> { context.reload() }

        assertEquals(1, context.get<ShopSettings>().price)
        assertEquals(0, context.get<Counter>().reloads)
    }
}
