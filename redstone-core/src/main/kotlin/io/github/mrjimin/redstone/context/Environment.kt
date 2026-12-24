package io.github.mrjimin.redstone.context

import io.github.mrjimin.redstone.config.ConfigSource

/** application.yml, overridden by application-{profile}.yml for each of `redstone.profiles.active`. */
class Environment(source: ConfigSource) {
    val activeProfiles: List<String>
    val properties: Map<String, Any?>

    init {
        val base = source.load("application.yml")
        activeProfiles = find(base, "redstone.profiles.active")?.toString()
            ?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
        properties = activeProfiles.fold(base) { merged, profile ->
            merge(merged, source.load("application-$profile.yml"))
        }
    }

    operator fun get(path: String): Any? = find(properties, path)

    private fun find(root: Map<*, *>, path: String): Any? =
        path.split('.').fold(root as Any?) { node, key -> (node as? Map<*, *>)?.get(key) }

    private fun merge(base: Map<String, Any?>, override: Map<*, *>): Map<String, Any?> {
        val result = LinkedHashMap(base)
        override.forEach { (key, value) ->
            val name = key.toString()
            val previous = result[name]
            result[name] = if (previous is Map<*, *> && value is Map<*, *>) {
                merge(previous.entries.associate { it.key.toString() to it.value }, value)
            } else {
                value
            }
        }
        return result
    }
}
