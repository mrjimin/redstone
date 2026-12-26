package io.github.mrjimin.redstone.paper.data

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataHolder
import org.bukkit.persistence.PersistentDataType
import kotlin.reflect.KClass

/** A typed key of the persistent data of entities, items and blocks. Create one with [dataKey]. */
class DataKey<T : Any> @PublishedApi internal constructor(id: String, kind: KClass<T>) {
    val key: NamespacedKey = requireNotNull(NamespacedKey.fromString(id)) { "Invalid key: $id" }

    @Suppress("UNCHECKED_CAST")
    private val type = when (kind) {
        String::class -> PersistentDataType.STRING
        Int::class -> PersistentDataType.INTEGER
        Long::class -> PersistentDataType.LONG
        Double::class -> PersistentDataType.DOUBLE
        Float::class -> PersistentDataType.FLOAT
        Boolean::class -> PersistentDataType.BOOLEAN
        else -> error("Unsupported data type: ${kind.simpleName}")
    } as PersistentDataType<Any, T>

    internal fun read(container: PersistentDataContainer): T? = container.get(key, type)

    internal fun write(container: PersistentDataContainer, value: T?) {
        if (value == null) container.remove(key) else container.set(key, type, value)
    }
}

/** A key such as `dataKey<Int>("myplugin:level")`. */
inline fun <reified T : Any> dataKey(id: String): DataKey<T> = DataKey(id, T::class)

operator fun <T : Any> PersistentDataHolder.get(key: DataKey<T>): T? = key.read(persistentDataContainer)

/** A null [value] removes the data. */
operator fun <T : Any> PersistentDataHolder.set(key: DataKey<T>, value: T?) = key.write(persistentDataContainer, value)

operator fun <T : Any> ItemStack.get(key: DataKey<T>): T? = itemMeta?.let { key.read(it.persistentDataContainer) }

operator fun <T : Any> ItemStack.set(key: DataKey<T>, value: T?) {
    editMeta { key.write(it.persistentDataContainer, value) }
}
