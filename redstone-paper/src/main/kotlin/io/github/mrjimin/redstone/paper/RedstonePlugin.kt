package io.github.mrjimin.redstone.paper

import io.github.mrjimin.redstone.ApplicationRunner
import io.github.mrjimin.redstone.annotation.RedstoneApplication
import io.github.mrjimin.redstone.context.RedstoneContext
import io.github.mrjimin.redstone.paper.annotation.Command
import io.github.mrjimin.redstone.paper.annotation.Lang
import io.github.mrjimin.redstone.paper.command.CommandRegistrar
import io.github.mrjimin.redstone.paper.config.YamlConfigSource
import io.github.mrjimin.redstone.paper.error.ErrorHandlers
import io.github.mrjimin.redstone.paper.message.LangProperties
import io.github.mrjimin.redstone.paper.message.LangProxy
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.event.ListenerRegistrar
import io.github.mrjimin.redstone.paper.menu.MenuSupport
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
import kotlin.reflect.KClass
import kotlin.reflect.full.hasAnnotation

/** Base class of a Redstone plugin. */
abstract class RedstonePlugin : JavaPlugin() {
    private val type = applicationClass(javaClass)
    private val context = RedstoneContext(YamlConfigSource(this), type.classLoader)
    private val mainDispatcher = BukkitDispatcher(this)
    private val errors = CoroutineExceptionHandler { _, error -> logger.log(Level.SEVERE, "Unhandled error", error) }
    private val scope = CoroutineScope(SupervisorJob() + errors + Dispatchers.Default)

    /** A bean of the application, for code that Redstone does not create, such as a test. */
    fun <T : Any> getBean(type: KClass<T>): T = context.get(type)

    final override fun onEnable() {
        val startedAt = System.nanoTime()
        try {
            boot()
        } catch (e: Throwable) {
            logger.log(Level.SEVERE, "Failed to start $name", e)
            server.pluginManager.disablePlugin(this)
            return
        }
        val seconds = (System.nanoTime() - startedAt) / 1_000_000_000.0
        logger.info("Started $name in ${"%.3f".format(seconds)} seconds (${context.beans().size} beans)")
    }

    final override fun onDisable() {
        scope.cancel()
        context.close { instance, error ->
            logger.log(Level.SEVERE, "Failed to destroy ${instance::class.simpleName}", error)
        }
    }

    private fun boot() {
        val application = checkNotNull(type.getAnnotation(RedstoneApplication::class.java)) {
            "${javaClass.simpleName} is missing @RedstoneApplication"
        }
        if (application.banner) printBanner()
        logger.info("Starting $name using Java ${Runtime.version().feature()} and ${server.name} ${server.version}")

        context.registerSingleton(this)
        context.registerSingleton(scope, "redstoneScope")
        context.registerSingleton(mainDispatcher, "bukkitDispatcher")
        context.register(MenuSupport::class, LangProperties::class, Messages::class)
        val languages = context.findAnnotated(type, Lang::class, *application.scanBasePackages).map { lang ->
            LangProxy(lang, { context.get(Messages::class) }).also { context.registerSingleton(it.instance, lang.name) }
        }
        context.importFrom(type.kotlin)
        context.scan(type, *application.scanBasePackages)
        context.loadAutoConfigurations(type, *application.exclude)
        val profiles = context.environment.activeProfiles
        logger.info(
            if (profiles.isEmpty()) "No active profile set"
            else "The following profiles are active: ${profiles.joinToString()}",
        )
        context.refresh()

        val messages = context.get(Messages::class)
        languages.flatMap { it.keys }.filterNot(messages::has).forEach { logger.warning("Missing message: $it") }

        val beans = context.beans()
        val errorHandlers = ErrorHandlers(beans, logger)
        val listeners = ListenerRegistrar(this, scope + mainDispatcher, errorHandlers::handle).register(beans)
        CommandRegistrar(this, context, scope + mainDispatcher, errorHandlers::handle).register(beans)
        ScheduledRegistrar(scope, logger, errorHandlers::handle).register(beans)

        val commands = beans.count { it::class.hasAnnotation<Command>() }
        logger.info("Mapped $commands commands and $listeners listeners")
        beans.filterIsInstance<ApplicationRunner>().forEach(ApplicationRunner::run)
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
