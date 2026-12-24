package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotation.ConditionalOnMissingBean
import io.github.mrjimin.redstone.annotation.ConditionalOnProperty
import io.github.mrjimin.redstone.annotation.Value
import io.github.mrjimin.redstone.beans.BeanPostProcessor
import io.github.mrjimin.redstone.config.ConfigSource
import io.github.mrjimin.redstone.context.RedstoneContext
import kotlin.test.Test
import kotlin.test.assertEquals

private class Shop(
    @Value("shop.tax") val tax: Double,
    @Value("shop.name:market") val name: String,
    @Value("shop.size:3") val size: Int,
)

private interface Greeter

private class CustomGreeter : Greeter

@ConditionalOnMissingBean(Greeter::class)
private class DefaultGreeter : Greeter

@ConditionalOnProperty("shop.enabled", havingValue = "true")
private class Optional

private class Marked {
    var marked = false
}

private class Marker : BeanPostProcessor {
    override fun process(bean: Any) {
        if (bean is Marked) bean.marked = true
    }
}

class BootFeaturesTest {
    private val files = mapOf(
        "application.yml" to mapOf(
            "redstone" to mapOf("profiles" to mapOf("active" to "dev")),
            "shop" to mapOf("tax" to 0.1, "enabled" to false),
        ),
        "application-dev.yml" to mapOf("shop" to mapOf("tax" to 0.0)),
    )

    private fun context() = RedstoneContext(ConfigSource { files[it].orEmpty() })

    @Test
    fun injectsValuesWithProfileOverride() {
        val context = context()
        context.register(Shop::class)
        context.refresh()
        val shop = context.get<Shop>()

        assertEquals(0.0, shop.tax)
        assertEquals("market", shop.name)
        assertEquals(3, shop.size)
    }

    @Test
    fun backsOffWhenBeanExists() {
        val context = context()
        context.register(CustomGreeter::class, DefaultGreeter::class, Optional::class)
        context.refresh()

        assertEquals(1, context.getAll(Greeter::class).size)
        assertEquals(0, context.getAll(Optional::class).size)
    }

    @Test
    fun appliesPostProcessors() {
        val context = context()
        context.register(Marked::class, Marker::class)
        context.refresh()

        assertEquals(true, context.get<Marked>().marked)
    }
}
