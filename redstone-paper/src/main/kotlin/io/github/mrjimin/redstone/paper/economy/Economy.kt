package io.github.mrjimin.redstone.paper.economy

import org.bukkit.OfflinePlayer
import org.bukkit.plugin.java.JavaPlugin
import java.lang.reflect.InvocationTargetException

/**
 * The economy that another plugin provides through Vault or VaultUnlocked. Add
 * `serverDependencies { register("Vault") { required = false } }` to `redstone { }`.
 */
class Economy internal constructor(private val plugin: JavaPlugin) {

    /** Whether Vault and an economy plugin are there. */
    val isAvailable: Boolean get() = provider() != null

    fun balance(player: OfflinePlayer): Double = call("getBalance", player) as Double

    fun has(player: OfflinePlayer, amount: Double): Boolean = balance(player) >= amount

    /** False when the player has too little or the economy refuses. */
    fun withdraw(player: OfflinePlayer, amount: Double): Boolean =
        valid(amount) && has(player, amount) && succeeded(call("withdrawPlayer", player, amount))

    fun deposit(player: OfflinePlayer, amount: Double): Boolean =
        valid(amount) && succeeded(call("depositPlayer", player, amount))

    fun format(amount: Double): String {
        val (economy, type) = required()
        return type.getMethod("format", Double::class.javaPrimitiveType).invoke(economy, amount) as String
    }

    private fun valid(amount: Double): Boolean {
        require(amount.isFinite() && amount >= 0) { "amount must not be negative" }
        return true
    }

    private fun call(name: String, player: OfflinePlayer, amount: Double? = null): Any {
        val (economy, type) = required()
        return try {
            if (amount == null) type.getMethod(name, OfflinePlayer::class.java).invoke(economy, player)
            else type.getMethod(name, OfflinePlayer::class.java, Double::class.javaPrimitiveType)
                .invoke(economy, player, amount)
        } catch (e: InvocationTargetException) {
            throw e.targetException
        }
    }

    private fun succeeded(response: Any) =
        response.javaClass.getMethod("transactionSuccess").invoke(response) as Boolean

    private fun required() = checkNotNull(provider()) { "No economy: install Vault and an economy plugin" }

    private fun provider(): Pair<Any, Class<*>>? {
        val vault = plugin.server.pluginManager.getPlugin("Vault")?.takeIf { it.isEnabled } ?: return null
        val type = vault.javaClass.classLoader.loadClass("net.milkbowl.vault.economy.Economy")
        val economy: Any = plugin.server.servicesManager.getRegistration(type)?.provider ?: return null
        return economy to type
    }
}
