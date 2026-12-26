package io.github.mrjimin.redstone.paper.cooldown

/** Cooldowns that several servers share. redstone-database provides one. Both functions block. */
interface SharedCooldowns {
    /** Writes [changes] in their order. */
    fun save(changes: List<CooldownChange>)

    /** The cooldowns still running, of [owners] or of everyone. */
    fun load(owners: List<String>? = null): List<CooldownChange>
}

/** [until] is in milliseconds since 1970, and 0 removes the cooldown. */
data class CooldownChange(val owner: String, val key: String, val until: Long)
