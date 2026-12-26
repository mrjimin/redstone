package io.github.mrjimin.example

import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.test.RedstoneTest
import io.github.mrjimin.redstone.test.TestServer
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RedstoneTest(ExamplePlugin::class)
class ItemTest(private val server: TestServer) {
    @Test
    fun givesAnItemOfCode() {
        val player = server.addPlayer("jimin")

        player.command("items get healing_apple")

        val stack = player.mock.inventory.getItem(0)
        assertEquals("healing_apple", server.bean<ItemRegistry>().of(stack)?.id)
    }

    @Test
    fun readsItemsYml() {
        assertTrue("welcome_stick" in server.bean<ItemRegistry>().ids)
        assertTrue(File(server.plugin.dataFolder, "items/components.yml").isFile)
    }
}
