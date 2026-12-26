package io.github.mrjimin.redstone.paper.item

import io.github.mrjimin.redstone.paper.data.DataKey
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataContainer

/**
 * An item of a plugin. Texts are a key of `lang/<locale>.yml` or the text itself.
 *
 * Extend it and add `@Item("id")`, or build one with [item].
 */
open class RedstoneItem private constructor(
    internal val source: String?,
    internal val original: ItemStack?,
) {
    constructor(material: Material) : this(material.name, null)

    /** A material such as `diamond`, or `factory:reference` of a [RedstoneItemFactory]. */
    constructor(source: String) : this(source, null)

    internal constructor(stack: ItemStack) : this(null, stack.clone())

    /** The id it is registered with, or null for an item of a menu or of [asRedstone]. */
    var id: String? = null
        internal set
    internal var renderer: ItemRenderer? = null

    internal var name: String? = null
    internal val lore = mutableListOf<String>()
    internal var amount: Int? = null
    internal var glow: Boolean? = null
    internal var model: String? = null
    internal var unbreakable = false
    internal var maxStackSize: Int? = null
    internal val enchants = mutableListOf<Pair<String, Int>>()
    internal val flags = mutableListOf<ItemFlag>()
    internal val placeholders = mutableMapOf<String, Any?>()
    internal val handlers = mutableMapOf<ItemTrigger, ItemHandler>()
    internal val data = mutableListOf<(PersistentDataContainer) -> Unit>()
    internal val components = mutableListOf<String>()
    internal var skullOwner: String? = null
    internal var clientBound: RedstoneItem? = null

    fun name(text: String) {
        name = text
    }

    /** A lang key with a list becomes one line for each entry. */
    fun lore(vararg texts: String) {
        lore += texts
    }

    fun amount(value: Int) {
        require(value in 1..99) { "amount must be between 1 and 99" }
        amount = value
    }

    fun glow(value: Boolean = true) {
        glow = value
    }

    /** The `item_model` of a resource pack, such as `myplugin:ruby`. */
    fun model(key: String) {
        model = key
    }

    fun unbreakable(value: Boolean = true) {
        unbreakable = value
    }

    fun maxStackSize(value: Int) {
        require(value in 1..99) { "maxStackSize must be between 1 and 99" }
        maxStackSize = value
    }

    /** [enchantment] is a key such as `sharpness`. */
    fun enchant(enchantment: String, level: Int) {
        enchants += enchantment to level
    }

    fun flags(vararg values: ItemFlag) {
        flags += values
    }

    /**
     * A data component as in the `/give` command, such as `food={nutrition:4,saturation:2}`.
     * Only for items made of a material.
     */
    fun component(value: String) {
        components += value
    }

    /** The player whose head a `player_head` shows. `%player%` is the viewer. */
    fun skullOwner(name: String) {
        skullOwner = name
    }

    /** Persistent data of every stack of this item. */
    fun <T : Any> data(key: DataKey<T>, value: T) {
        data += { key.write(it, value) }
    }

    /**
     * How the item looks to players, while the server keeps the item as it is. Needs redstone-nms.
     * Only what [setup] sets changes, and [material] is the material players see.
     */
    fun clientBound(material: Material? = null, setup: RedstoneItem.() -> Unit) {
        val shown = material?.name ?: requireNotNull(source) { "clientBound needs a material" }
        clientBound = RedstoneItem(shown).apply(setup)
    }

    /** A value for `{key}` in the texts of this item. */
    fun placeholder(key: String, value: Any?) {
        placeholders[key] = value
    }

    /** Runs [handler] on [triggers], at most once in [cooldown] seconds for each player. */
    fun on(vararg triggers: ItemTrigger, cooldown: Int = 0, handler: suspend (ItemUse) -> Unit) {
        val entry = ItemHandler(cooldown, handler)
        triggers.forEach { handlers[it] = entry }
    }

    fun onRightClick(cooldown: Int = 0, handler: suspend (ItemUse) -> Unit) =
        on(ItemTrigger.RIGHT_CLICK, cooldown = cooldown, handler = handler)

    fun onLeftClick(cooldown: Int = 0, handler: suspend (ItemUse) -> Unit) =
        on(ItemTrigger.LEFT_CLICK, cooldown = cooldown, handler = handler)

    /** Changes that have no function here. Runs after all of them. */
    protected open fun customize(meta: ItemMeta, viewer: Player?) {}

    internal fun apply(meta: ItemMeta, viewer: Player?) = customize(meta, viewer)

    /** A stack in the language of [viewer]. Only for registered items. */
    fun create(viewer: Player? = null, vararg values: Pair<String, Any?>): ItemStack =
        checkNotNull(renderer) { "This item is not registered. Add @Item or use ItemRegistry.create" }
            .render(this, viewer, values.toMap())
}

internal class ItemHandler(val cooldown: Int, val run: suspend (ItemUse) -> Unit)

/** An item from a material, for a menu or a `@Item` function. */
fun item(material: Material, setup: RedstoneItem.() -> Unit = {}): RedstoneItem = RedstoneItem(material).apply(setup)

/** An item from a material name or `factory:reference`. */
fun item(source: String, setup: RedstoneItem.() -> Unit = {}): RedstoneItem = RedstoneItem(source).apply(setup)

/** Wraps a copy of this stack, such as one of another plugin, for use in a menu. */
fun ItemStack.asRedstone(setup: RedstoneItem.() -> Unit = {}): RedstoneItem = RedstoneItem(this).apply(setup)
