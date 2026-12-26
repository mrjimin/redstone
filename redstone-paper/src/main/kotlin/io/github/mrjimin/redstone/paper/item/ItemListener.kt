package io.github.mrjimin.redstone.paper.item

import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.error.ErrorContext
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import org.bukkit.block.Block
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.block.Action
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.ItemStack
import java.util.UUID
import java.util.logging.Level
import java.util.logging.Logger

/** Sends the uses of items to their handlers. */
internal class ItemListener(
    private val items: ItemRegistry,
    private val messages: Messages,
    redstoneScope: CoroutineScope,
    private val bukkitDispatcher: BukkitDispatcher,
) {
    private val scope = redstoneScope
    private val cooldowns = HashMap<Pair<UUID, String>, Long>()
    var onError: (Throwable, ErrorContext) -> Boolean = { _, _ -> false }

    @Subscribe
    fun onInteract(event: PlayerInteractEvent) {
        val right = when (event.action) {
            Action.RIGHT_CLICK_AIR, Action.RIGHT_CLICK_BLOCK -> true
            Action.LEFT_CLICK_AIR, Action.LEFT_CLICK_BLOCK -> false
            else -> return
        }
        val sneaking = event.player.isSneaking
        val plain = if (right) ItemTrigger.RIGHT_CLICK else ItemTrigger.LEFT_CLICK
        val shift = if (right) ItemTrigger.SHIFT_RIGHT_CLICK else ItemTrigger.SHIFT_LEFT_CLICK
        // A click in the air starts out as cancelled, so cancel() denies both results.
        val cancel = object : Cancellable {
            override fun isCancelled() = event.useItemInHand() == Event.Result.DENY
            override fun setCancelled(cancel: Boolean) {
                val result = if (cancel) Event.Result.DENY else Event.Result.DEFAULT
                event.setUseItemInHand(result)
                event.setUseInteractedBlock(result)
            }
        }
        val triggers = if (sneaking) listOf(shift, plain) else listOf(plain)
        use(event.player, event.item, triggers, event.clickedBlock, null, cancel)
    }

    @Subscribe
    fun onHit(event: EntityDamageByEntityEvent) {
        val player = event.damager as? Player ?: return
        use(player, player.inventory.itemInMainHand, listOf(ItemTrigger.HIT), null, event.entity, event)
    }

    @Subscribe
    fun onDrop(event: PlayerDropItemEvent) {
        use(event.player, event.itemDrop.itemStack, listOf(ItemTrigger.DROP), null, null, event)
    }

    @Subscribe
    fun onQuit(event: PlayerQuitEvent) {
        val now = System.currentTimeMillis()
        cooldowns.values.removeIf { it <= now }
    }

    private fun use(
        player: Player,
        stack: ItemStack?,
        triggers: List<ItemTrigger>,
        block: Block?,
        entity: Entity?,
        event: Cancellable,
    ) {
        val item = items.of(stack) ?: return
        val trigger = triggers.firstOrNull { it in item.handlers } ?: return
        val handler = item.handlers.getValue(trigger)
        if (handler.cooldown > 0 && !ready(player, "${item.id}:$trigger", handler.cooldown)) return

        val use = ItemUse(player, item, stack!!, trigger, block, entity, event)
        val context = ErrorContext("Item ${item.id}", player)
        scope.launch(bukkitDispatcher.of(player), start = CoroutineStart.UNDISPATCHED) {
            try {
                handler.run(use)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!onError(e, context)) Logger.getLogger("Redstone").log(Level.SEVERE, "Item ${item.id} failed", e)
            }
        }
    }

    private fun ready(player: Player, key: String, seconds: Int): Boolean {
        val now = System.currentTimeMillis()
        val until = cooldowns[player.uniqueId to key] ?: 0
        if (now < until) {
            val left = (until - now + 999) / 1000
            messages.send(player, "redstone.command.cooldown", "seconds" to left)
            return false
        }
        cooldowns[player.uniqueId to key] = now + seconds * 1000L
        return true
    }
}
