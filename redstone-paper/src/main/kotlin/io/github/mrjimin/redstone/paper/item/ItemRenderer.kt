package io.github.mrjimin.redstone.paper.item

import io.github.mrjimin.redstone.paper.message.Messages
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.inventory.meta.SkullMeta
import org.bukkit.persistence.PersistentDataType

/** Turns a [RedstoneItem] into the stack a viewer sees. */
internal class ItemRenderer(
    private val messages: Messages,
    val idKey: NamespacedKey,
    private val namespace: String,
    private val factories: Map<String, RedstoneItemFactory>,
) {
    fun render(item: RedstoneItem, viewer: Player?, values: Map<String, Any?>): ItemStack {
        val stack = base(item)
        val placeholders = item.placeholders + values
        item.amount?.let { stack.amount = it }
        stack.editMeta { meta -> decorate(meta, item, viewer, placeholders) }
        return stack
    }

    /** [stack] with the look of [view]. Everything [view] does not set stays as it is. */
    fun show(stack: ItemStack, view: RedstoneItem, viewer: Player, placeholders: Map<String, Any?>): ItemStack {
        val template = base(view)
        val shown = if (template.type == stack.type) stack.clone() else stack.withType(template.type)
        if (view.components.isNotEmpty()) shown.copyDataFrom(template) { template.isDataOverridden(it) }
        shown.editMeta { decorate(it, view, viewer, placeholders + view.placeholders) }
        return shown
    }

    /** Fails early for a material or factory that does not exist. */
    fun check(item: RedstoneItem) {
        base(item)
        item.enchants.forEach { enchantment(it.first) }
        item.clientBound?.let(::check)
    }

    private fun decorate(meta: ItemMeta, item: RedstoneItem, viewer: Player?, placeholders: Map<String, Any?>) {
        item.name?.let { meta.displayName(texts(it, viewer, placeholders).firstOrNull()) }
        if (item.lore.isNotEmpty()) meta.lore(item.lore.flatMap { texts(it, viewer, placeholders) })
        item.glow?.let { meta.setEnchantmentGlintOverride(it) }
        item.model?.let { meta.itemModel = requireNotNull(NamespacedKey.fromString(it)) { "Invalid model: $it" } }
        if (item.unbreakable) meta.isUnbreakable = true
        item.maxStackSize?.let { meta.setMaxStackSize(it) }
        item.enchants.forEach { (key, level) -> meta.addEnchant(enchantment(key), level, true) }
        item.flags.forEach { meta.addItemFlags(it) }
        item.data.forEach { it(meta.persistentDataContainer) }
        item.skullOwner?.let { owner -> skull(meta, owner, viewer, placeholders) }
        item.apply(meta, viewer)
        item.id?.let { meta.persistentDataContainer.set(idKey, PersistentDataType.STRING, namespace + it) }
    }

    private fun texts(text: String, viewer: Player?, placeholders: Map<String, Any?>): List<Component> =
        messages.text(viewer, text, placeholders)

    private fun base(item: RedstoneItem): ItemStack {
        item.original?.let { return it.clone() }
        val source = item.source!!
        require(item.components.isEmpty() || ':' !in source || source.startsWith("minecraft:")) {
            "components only work with a material: $source"
        }
        val separator = source.indexOf(':')
        val prefix = if (separator < 0) "minecraft" else source.substring(0, separator)
        val reference = source.substring(separator + 1)
        if (prefix != "minecraft") {
            val factory = requireNotNull(factories[prefix]) { "Unknown item factory: $prefix" }
            return requireNotNull(factory.create(reference)) { "Unknown item: $source" }.clone()
        }
        val material = requireNotNull(Material.matchMaterial(reference)) { "Unknown material: $source" }
        if (item.components.isEmpty()) return ItemStack(material)
        return Bukkit.getItemFactory().createItemStack("${material.key}[${item.components.joinToString(",")}]")
    }

    /** Only players who joined this server before are looked up, so that nothing waits for Mojang. */
    private fun skull(meta: ItemMeta, owner: String, viewer: Player?, placeholders: Map<String, Any?>) {
        if (meta !is SkullMeta) return
        val name = PLACEHOLDER.replace(owner) { match ->
            val key = match.groupValues[1]
            placeholders[key]?.toString() ?: viewer?.name?.takeIf { key == "player" } ?: match.value
        }
        meta.owningPlayer = Bukkit.getPlayerExact(name) ?: Bukkit.getOfflinePlayerIfCached(name)
    }

    private fun enchantment(name: String) = requireNotNull(
        NamespacedKey.fromString(name.lowercase())?.let {
            RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).get(it)
        },
    ) { "Unknown enchantment: $name" }

    private companion object {
        val PLACEHOLDER = Regex("%([A-Za-z0-9_-]+)%")
    }
}
