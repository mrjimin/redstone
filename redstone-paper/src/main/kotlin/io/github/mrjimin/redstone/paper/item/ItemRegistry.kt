package io.github.mrjimin.redstone.paper.item

import io.github.mrjimin.redstone.context.Reloadable
import io.github.mrjimin.redstone.paper.data.bundledYaml
import io.github.mrjimin.redstone.paper.annotation.Item
import io.github.mrjimin.redstone.paper.annotation.ItemFactory
import io.github.mrjimin.redstone.paper.annotation.OnUse
import io.github.mrjimin.redstone.paper.annotation.Cooldown
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.script.Scripts
import org.bukkit.GameMode
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.lang.reflect.InvocationTargetException
import kotlin.reflect.KFunction
import kotlin.reflect.full.callSuspend
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.hasAnnotation
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.isAccessible

/** The items of the plugin: those of code and those of items.yml. */
class ItemRegistry internal constructor(
    private val plugin: JavaPlugin,
    private val messages: Messages,
    private val scripts: Scripts,
) : Reloadable {
    private val factories = mutableMapOf<String, RedstoneItemFactory>()
    private val code = LinkedHashMap<String, RedstoneItem>()
    // Also read while packets are written.
    @Volatile
    private var file = emptyMap<String, RedstoneItem>()

    private val namespace = plugin.name.lowercase() + ":"
    internal val renderer by lazy {
        ItemRenderer(messages, NamespacedKey.fromString("redstone:id")!!, namespace, factories)
    }

    val ids: Set<String> get() = code.keys + file.keys

    init {
        scripts.items = this
    }

    operator fun get(id: String): RedstoneItem? = code[id] ?: file[id]

    /** The registered item of [stack], or null. */
    fun of(stack: ItemStack?): RedstoneItem? {
        if (stack == null || stack.type.isAir) return null
        val id = stack.itemMeta?.persistentDataContainer?.get(renderer.idKey, PersistentDataType.STRING)
        // Another plugin of Redstone can use the same ids, so the value names the plugin.
        return id?.takeIf { it.startsWith(namespace) }?.let { get(it.removePrefix(namespace)) }
    }

    fun create(id: String, viewer: Player? = null, vararg values: Pair<String, Any?>): ItemStack =
        create(require(id), viewer, *values)

    fun create(item: RedstoneItem, viewer: Player? = null, vararg values: Pair<String, Any?>): ItemStack =
        renderer.render(item, viewer, values.toMap())

    /** Puts the item into the inventory of [player], and drops what does not fit. */
    fun give(player: Player, item: RedstoneItem, amount: Int = 1) {
        require(amount > 0) { "amount must be positive" }
        var left = amount
        while (left > 0) {
            val stack = create(item, player)
            stack.amount = minOf(left, stack.maxStackSize)
            left -= stack.amount
            player.inventory.addItem(stack).values.forEach { player.world.dropItemNaturally(player.location, it) }
        }
    }

    fun give(player: Player, id: String, amount: Int = 1) = give(player, require(id), amount)

    /**
     * [stack] as [viewer] sees it, or null when it looks as it is stored.
     * For redstone-nms, which calls it while packets are written.
     */
    fun display(stack: ItemStack, viewer: Player): ItemStack? {
        val item = of(stack) ?: return null
        val view = item.clientBound ?: return null
        val shown = renderer.show(stack, view, viewer, item.placeholders)
        // A creative client sends stacks back to the server, so it carries the real one along.
        if (viewer.gameMode == GameMode.CREATIVE) {
            val original = stack.serializeAsBytes()
            shown.editMeta { it.persistentDataContainer.set(ORIGINAL, PersistentDataType.BYTE_ARRAY, original) }
        }
        return shown
    }

    /** The stored stack of one made by [display] for a creative player, or null. */
    fun restore(shown: ItemStack): ItemStack? {
        val bytes = shown.itemMeta?.persistentDataContainer?.get(ORIGINAL, PersistentDataType.BYTE_ARRAY) ?: return null
        return ItemStack.deserializeBytes(bytes).also { it.amount = shown.amount }
    }

    /** Rewrites the name and lore of the items [player] carries, after a reload or a language change. */
    fun refresh(player: Player) {
        val inventory = player.inventory
        inventory.contents.forEachIndexed { slot, stack ->
            val item = of(stack) ?: return@forEachIndexed
            val fresh = create(item, player).itemMeta
            stack!!.editMeta {
                it.displayName(fresh.displayName())
                it.lore(fresh.lore())
            }
            inventory.setItem(slot, stack)
        }
    }

    private fun require(id: String) = requireNotNull(get(id)) { "Unknown item: $id" }

    /** Collects factories and items of the beans, then reads items.yml. */
    internal fun load(beans: List<Any>) {
        beans.forEach { bean ->
            val type = bean::class
            if (bean is RedstoneItemFactory) {
                val id = checkNotNull(type.findAnnotation<ItemFactory>()) { "${type.simpleName} needs @ItemFactory" }.id
                check(id != "minecraft" && factories.put(id, bean) == null) { "Item factory $id is already taken" }
            }
        }
        beans.forEach(::collect)
        onReload()
    }

    /** Reads items.yml and every YAML file of the items folder. */
    override fun onReload() {
        val main = File(plugin.dataFolder, "items.yml")
        if (!main.exists() && plugin.getResource("items.yml") != null) plugin.saveResource("items.yml", false)
        val folder = File(plugin.dataFolder, "items")
        if (!folder.exists()) bundledYaml(plugin, "items").forEach { plugin.saveResource(it, false) }
        val more = folder.walk().filter { it.isFile && it.extension == "yml" }.sorted()

        val loaded = LinkedHashMap<String, RedstoneItem>()
        (listOf(main).filter { it.isFile } + more).forEach { source ->
            ItemFile(plugin, scripts).read(source).forEach { (id, item) ->
                item.id = id
                item.renderer = renderer
                runCatching {
                    check(ID.matches(id)) { "Invalid item id" }
                    check(id !in code) { "code already has an item with this id" }
                    check(id !in loaded) { "another file already has this id" }
                    renderer.check(item)
                    loaded[id] = item
                }.onFailure { plugin.logger.warning("${source.name}: $id: ${it.message}") }
            }
        }
        file = loaded
    }

    private fun collect(bean: Any) {
        val type = bean::class
        type.findAnnotation<Item>()?.let { info ->
            val item = checkNotNull(bean as? RedstoneItem) { "${type.simpleName}: @Item needs a RedstoneItem" }
            type.memberFunctions.filter { it.hasAnnotation<OnUse>() }.forEach { bind(bean, item, it) }
            add(info.id, item)
        }
        type.memberFunctions.forEach { function ->
            val info = function.findAnnotation<Item>() ?: return@forEach
            val name = "${type.simpleName}.${function.name}"
            check(function.valueParameters.isEmpty()) { "$name: an @Item function has no parameters" }
            function.isAccessible = true
            add(info.id, checkNotNull(function.call(bean) as? RedstoneItem) { "$name must return a RedstoneItem" })
        }
    }

    private fun add(id: String, item: RedstoneItem) {
        check(ID.matches(id)) { "Invalid item id: $id" }
        check(item.id == null) { "Item $id is already registered as ${item.id}" }
        item.id = id
        item.renderer = renderer
        renderer.check(item)
        check(code.put(id, item) == null) { "Two items have the id $id" }
    }

    private fun bind(bean: Any, item: RedstoneItem, function: KFunction<*>) {
        val name = "${bean::class.simpleName}.${function.name}"
        val types = function.valueParameters.map { it.type.classifier }
        check(types.all { it == Player::class || it == ItemUse::class }) {
            "$name: the parameters can only be Player and ItemUse"
        }
        function.isAccessible = true
        val triggers = function.findAnnotation<OnUse>()!!.value
        val cooldown = function.findAnnotation<Cooldown>()?.seconds ?: 0
        item.on(*triggers, cooldown = cooldown) { use ->
            val arguments = types.map { if (it == Player::class) use.player else use }.toTypedArray()
            try {
                if (function.isSuspend) function.callSuspend(bean, *arguments) else function.call(bean, *arguments)
            } catch (e: InvocationTargetException) {
                throw e.targetException
            }
        }
    }

    private companion object {
        val ORIGINAL by lazy { NamespacedKey.fromString("redstone:original")!! }
        val ID = Regex("[a-z0-9_.\\-]+")
    }
}
