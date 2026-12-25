package io.github.mrjimin.redstone.test

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.ItemStack
import org.mockbukkit.mockbukkit.entity.PlayerMock

/** A player of a [TestServer]. Messages are read as plain text, without colors. */
class TestPlayer internal constructor(
    val mock: PlayerMock,
    private val server: TestServer,
) {
    /** Runs a command such as `"shop buy 3"`. */
    fun command(line: String) {
        mock.performCommand(line.removePrefix("/"))
    }

    /** The next message, waiting up to [timeoutMillis] for coroutines, or null. */
    fun nextMessage(timeoutMillis: Long = 1000): String? {
        val deadline = System.currentTimeMillis() + timeoutMillis
        while (true) {
            mock.nextComponentMessage()?.let { return it.plain() }
            if (System.currentTimeMillis() >= deadline) return null
            server.tick()
            Thread.sleep(5)
        }
    }

    /** Reads messages until one contains [expected]. */
    fun assertMessage(expected: String) {
        val seen = mutableListOf<String>()
        while (true) {
            val message = nextMessage()
                ?: throw AssertionError("No message with \"$expected\" for ${mock.name}. Received: $seen")
            if (expected in message) return
            seen += message
        }
    }

    fun assertNoMessage() {
        val message = nextMessage(100) ?: return
        throw AssertionError("${mock.name} received: $message")
    }

    /** Every message received so far, after running one tick. */
    fun messages(): List<String> {
        server.tick()
        return generateSequence { mock.nextComponentMessage() }.map { it.plain() }.toList()
    }

    /** Gives a permission, such as `"shop.reload"`. */
    fun grant(permission: String) {
        mock.addAttachment(server.plugin, permission, true)
    }

    /** The title of the open menu. */
    fun menuTitle(): String {
        checkMenu()
        return LegacyComponentSerializer.legacySection().deserialize(mock.openInventory.title).plain()
    }

    /** The item of the open menu in [slot], or null. */
    fun menuItem(slot: Int): ItemStack? {
        checkMenu()
        return mock.openInventory.topInventory.getItem(slot)
    }

    /** Clicks [slot] of the open menu. */
    fun click(slot: Int, type: ClickType = ClickType.LEFT) {
        checkMenu()
        mock.simulateInventoryClick(mock.openInventory, type, slot)
        server.tick()
    }

    private fun checkMenu() {
        check(mock.openInventory.type != InventoryType.CRAFTING) { "${mock.name} has no open menu" }
    }

    fun quit() {
        mock.disconnect()
    }
}
