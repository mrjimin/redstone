package io.github.mrjimin.redstone.paper

import io.github.mrjimin.redstone.ApplicationRunner
import io.github.mrjimin.redstone.annotation.RedstoneApplication
import io.github.mrjimin.redstone.context.RedstoneContext
import io.github.mrjimin.redstone.event.EventBus
import io.github.mrjimin.redstone.paper.annotation.Command
import io.github.mrjimin.redstone.paper.annotation.Lang
import io.github.mrjimin.redstone.paper.command.CommandRegistrar
import io.github.mrjimin.redstone.paper.config.YamlConfigSource
import io.github.mrjimin.redstone.paper.cooldown.Cooldowns
import io.github.mrjimin.redstone.paper.economy.Economy
import io.github.mrjimin.redstone.paper.error.ErrorHandlers
import io.github.mrjimin.redstone.paper.event.ListenerRegistrar
import io.github.mrjimin.redstone.paper.event.RedstonePlayerEvent
import io.github.mrjimin.redstone.paper.item.ItemListener
import io.github.mrjimin.redstone.paper.item.ItemRegistry
import io.github.mrjimin.redstone.paper.menu.MenuSupport
import io.github.mrjimin.redstone.paper.menu.Menus
import io.github.mrjimin.redstone.paper.menu.PacketScreens
import io.github.mrjimin.redstone.paper.message.LangProperties
import io.github.mrjimin.redstone.paper.message.LangProxy
import io.github.mrjimin.redstone.paper.message.Messages
import io.github.mrjimin.redstone.paper.placeholder.PlaceholderRegistrar
import io.github.mrjimin.redstone.paper.prompt.Prompts
import io.github.mrjimin.redstone.paper.scheduler.BukkitDispatcher
import io.github.mrjimin.redstone.paper.scheduler.ScheduledRegistrar
import io.github.mrjimin.redstone.paper.screen.ScoreboardPackets
import io.github.mrjimin.redstone.paper.screen.Screens
import io.github.mrjimin.redstone.paper.screen.Sidebars
import io.github.mrjimin.redstone.paper.script.Scripts
import io.github.mrjimin.redstone.paper.tab.Tabs
import io.github.mrjimin.redstone.paper.stats.StatPlaceholders
import io.github.mrjimin.redstone.paper.stats.Stats
import kotlinx.coroutines.*
import org.bukkit.entity.Entity
import org.bukkit.event.player.PlayerEvent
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

    /** Why the plugin could not start, or null. */
    var startupFailure: Throwable? = null
        private set

    /** A bean of the application, for code that Redstone does not create, such as a test. */
    fun <T : Any> getBean(type: KClass<T>): T = context.get(type)

    final override fun onEnable() {
        val startedAt = System.nanoTime()
        try {
            boot()
        } catch (e: Throwable) {
            startupFailure = e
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
        context.register(
            MenuSupport::class, ItemRegistry::class, ItemListener::class, LangProperties::class, Messages::class,
            Economy::class, Screens::class, Sidebars::class, Prompts::class, PlaceholderRegistrar::class,
            Cooldowns::class, Stats::class, StatPlaceholders::class, Scripts::class, Menus::class,
            EventBus::class, PacketScreens::class, ScoreboardPackets::class, Tabs::class,
        )
        val languages = context.findAnnotated(type, Lang::class, *application.scanBasePackages).map { lang ->
            LangProxy(lang, { context.get(Messages::class) }, { context.get(Screens::class) }).also { context.registerSingleton(it.instance, lang.name) }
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
        warnOldSettings()

        val messages = context.get(Messages::class)
        languages.flatMap { it.keys }.filterNot(messages::has).forEach { logger.warning("Missing message: $it") }

        val beans = context.beans()
        val errorHandlers = ErrorHandlers(beans, logger)
        context.get(Scripts::class).load(beans)
        context.get(ItemRegistry::class).load(beans)
        context.get(Menus::class).load()
        context.get(Sidebars::class).load()
        context.get(Tabs::class).load()
        context.get(ItemListener::class).onError = errorHandlers::handle
        val bus = context.get(EventBus::class)
        val listeners = ListenerRegistrar(this, scope + mainDispatcher, bus, errorHandlers::handle) { event ->
            when (event) {
                is PlayerEvent -> mainDispatcher.of(event.player)
                is RedstonePlayerEvent -> mainDispatcher.of(event.player)
                else -> mainDispatcher
            }
        }.register(beans)
        CommandRegistrar(this, context, scope + mainDispatcher, errorHandlers::handle) { sender ->
            if (sender is Entity) mainDispatcher.of(sender) else mainDispatcher
        }.register(beans)
        context.get(PlaceholderRegistrar::class).register(beans)
        ScheduledRegistrar(scope, logger, errorHandlers::handle).register(beans)

        val commands = beans.count { it::class.hasAnnotation<Command>() }
        logger.info("Mapped $commands commands and $listeners listeners")
        beans.filterIsInstance<ApplicationRunner>().forEach(ApplicationRunner::run)
    }

    /** Before 2.0 the settings of a plugin were in application.yml. */
    private fun warnOldSettings() {
        val keys = YamlConfigSource(this).load("application.yml").keys - "redstone"
        if (keys.isNotEmpty()) {
            logger.warning("Move ${keys.joinToString()} from application.yml to config.yml")
        }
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
