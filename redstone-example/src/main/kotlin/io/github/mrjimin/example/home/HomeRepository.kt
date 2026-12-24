package io.github.mrjimin.example.home

import io.github.mrjimin.redstone.annotation.PostConstruct
import io.github.mrjimin.redstone.annotation.PreDestroy
import io.github.mrjimin.redstone.annotation.Repository
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class HomeRepository(plugin: JavaPlugin) {
    private val file = File(plugin.dataFolder, "homes.yml")
    private val homes = ConcurrentHashMap<UUID, List<String>>()

    fun find(owner: UUID): List<String> = homes[owner].orEmpty()

    fun add(owner: UUID, name: String, limit: Int): Boolean {
        var added = false
        homes.compute(owner) { _, current ->
            val names = current.orEmpty()
            added = names.size < limit && name !in names
            if (added) names + name else current
        }
        return added
    }

    @PostConstruct
    fun load() {
        if (!file.exists()) return
        val yaml = YamlConfiguration().apply { load(file) }
        yaml.getKeys(false).forEach { homes[UUID.fromString(it)] = yaml.getStringList(it) }
    }

    @PreDestroy
    @Synchronized
    fun save() {
        val yaml = YamlConfiguration()
        homes.forEach { (owner, names) -> yaml.set(owner.toString(), names) }
        yaml.save(file)
    }
}
