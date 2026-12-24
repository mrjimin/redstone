package io.github.mrjimin.redstone.paper

import io.github.mrjimin.redstone.annotation.RedstoneApplication
import io.github.mrjimin.redstone.context.RedstoneContext
import io.github.mrjimin.redstone.paper.command.CommandRegistrar
import io.github.mrjimin.redstone.paper.config.YamlConfigSource
import io.github.mrjimin.redstone.paper.event.ListenerRegistrar
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.github.mrjimin.redstone.paper.scheduler.ScheduledRegistrar
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.plus
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

/** Base class of a Redstone plugin. */
abstract class RedstonePlugin : JavaPlugin() {
    private val context = RedstoneContext(YamlConfigSource(this))
    private val mainDispatcher = BukkitDispatcher(this)
    private val errors = CoroutineExceptionHandler { _, error -> logger.log(Level.SEVERE, "Unhandled error", error) }
    private val scope = CoroutineScope(SupervisorJob() + errors + Dispatchers.Default)

    final override fun onEnable() {
        val startedAt = System.nanoTime()
        try {
            boot()
        } catch (e: Throwable) {
            logger.log(Level.SEVERE, "Failed to start $name", e)
            server.pluginManager.disablePlugin(this)
            return
        }
        val millis = (System.nanoTime() - startedAt) / 1_000_000
        logger.info("Started $name in $millis ms (${context.beans().size} beans)")
    }

    final override fun onDisable() {
        scope.cancel()
        context.close { instance, error ->
            logger.log(Level.SEVERE, "Failed to destroy ${instance::class.simpleName}", error)
        }
    }

    private fun boot() {
        val application = checkNotNull(javaClass.getAnnotation(RedstoneApplication::class.java)) {
            "${javaClass.simpleName} is missing @RedstoneApplication"
        }
        if (application.banner) printBanner()

        context.registerSingleton(this)
        context.registerSingleton(scope, "redstoneScope")
        context.registerSingleton(mainDispatcher, "bukkitDispatcher")
        context.importFrom(javaClass.kotlin)
        context.scan(javaClass, *application.scanBasePackages)
        context.refresh()

        val beans = context.beans()
        ListenerRegistrar(this).register(beans)
        CommandRegistrar(this, context, scope + mainDispatcher).register(beans)
        ScheduledRegistrar(scope, logger).register(beans)
    }

    private fun printBanner() {
        BANNER.lines().forEach(logger::info)
    }

    private companion object {
        val BANNER = """
             ____          _     _
            |  _ \ ___  __| |___| |_ ___  _ __   ___
            | |_) / _ \/ _` / __| __/ _ \| '_ \ / _ \
            |  _ <  __/ (_| \__ \ || (_) | | | |  __/
            |_| \_\___|\__,_|___/\__\___/|_| |_|\___|
             :: Redstone ::
        """.trimIndent()
    }
}
