package io.github.mrjimin.example

import io.github.mrjimin.redstone.event.EventBus
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.menu.MenuClickEvent
import io.github.mrjimin.redstone.paper.menu.Menus
import io.github.mrjimin.redstone.paper.stats.Stats
import io.github.mrjimin.redstone.test.RedstoneTest
import io.github.mrjimin.redstone.test.TestPlayer
import io.github.mrjimin.redstone.test.TestServer
import org.bukkit.Material
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RedstoneTest(ExamplePlugin::class)
class MenuTest(private val server: TestServer) {
    @Test
    fun loadsTheMenus() {
        // The mock server cannot read components, so menus made of such items load on a real server only.
        assertTrue(server.bean<Menus>().ids.containsAll(setOf("ranking", "shop")))
    }

    @Test
    fun givesTheDailyGiftOnlyOnce() {
        val player = server.addPlayer("jimin")
        server.bean<Menus>().open(player.mock, "shop")
        server.tick()

        repeat(2) {
            player.click(11)
            server.tick(2)
        }

        assertEquals(1, count(player, "healing_apple"))
    }

    @Test
    fun countsStatistics() {
        val player = server.addPlayer("jimin")
        val stats = server.bean<Stats>()

        stats.add(player.mock, "mined", 3.0)
        stats.add(player.mock, "mined")

        assertEquals(4.0, stats.get(player.mock, "mined"))
        assertEquals("jimin", stats.top("mined").first().name)
    }

    @Test
    fun showsTheRankingInAMenu() {
        val player = server.addPlayer("jimin")
        server.bean<Stats>().add(player.mock, "mined", 2.0)

        server.bean<Menus>().open(player.mock, "ranking")
        server.tick()

        assertEquals(Material.PLAYER_HEAD, player.menuItem(9)?.type)
    }

    @Test
    fun opensAMenuByCommand() {
        val player = server.addPlayer("jimin", op = true)

        player.command("menu open shop")
        server.tick()

        assertEquals(Material.CHEST, player.menuItem(11)?.type)
    }

    @Test
    fun aCancelledClickEventStopsTheMenu() {
        val player = server.addPlayer("jimin")
        server.bean<EventBus>().subscribe<MenuClickEvent> { it.isCancelled = true }
        server.bean<Menus>().open(player.mock, "shop")
        server.tick()

        player.click(11)
        server.tick(2)

        assertEquals(0, count(player, "healing_apple"))
    }

    private fun count(player: TestPlayer, id: String): Int {
        val items = server.bean<ItemRegistry>()
        return player.mock.inventory.contents.filterNotNull().filter { items.of(it)?.id == id }.sumOf { it.amount }
    }
}
