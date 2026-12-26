package io.github.mrjimin.redstone.paper.event

import io.github.mrjimin.redstone.event.EventBus
import io.github.mrjimin.redstone.event.RedstoneEvent
import io.github.mrjimin.redstone.paper.annotation.Subscribe
import io.github.mrjimin.redstone.paper.error.ErrorContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import org.bukkit.event.Event
import org.bukkit.event.Listener
import org.bukkit.plugin.EventExecutor
import org.bukkit.plugin.java.JavaPlugin
import java.lang.reflect.InvocationTargetException
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.full.callSuspend
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.isSubclassOf
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.isAccessible

internal class ListenerRegistrar(
    private val plugin: JavaPlugin,
    private val scope: CoroutineScope,
    private val bus: EventBus,
    private val onError: (Throwable, ErrorContext) -> Boolean = { _, _ -> false },
    private val dispatcher: (Any) -> CoroutineContext = { EmptyCoroutineContext },
) {
    private val handle = object : Listener {}

    /** Returns the number of beans that subscribe to events. */
    fun register(beans: List<Any>): Int = beans.count { bean ->
        check(bean !is Listener) {
            "${bean.javaClass.simpleName}: use @Listener and @Subscribe instead of Bukkit's Listener and @EventHandler"
        }
        val subscribers = bean::class.memberFunctions.mapNotNull { function ->
            function.findAnnotation<Subscribe>()?.let { function to it }
        }
        subscribers.forEach { (function, info) -> subscribe(bean, function, info) }
        subscribers.isNotEmpty()
    }

    private fun subscribe(bean: Any, function: KFunction<*>, info: Subscribe) {
        val type = function.valueParameters.singleOrNull()?.type?.classifier as? KClass<*>
        check(type != null && (type.isSubclassOf(Event::class) || type.isSubclassOf(RedstoneEvent::class))) {
            "${bean::class.simpleName}.${function.name}: the only parameter must be an event"
        }
        function.isAccessible = true

        if (type.isSubclassOf(RedstoneEvent::class)) {
            @Suppress("UNCHECKED_CAST")
            bus.subscribe(type as KClass<RedstoneEvent>, info.priority.ordinal, info.ignoreCancelled) {
                call(bean, function, it)
            }
            return
        }

        val eventType = type.java.asSubclass(Event::class.java)
        val executor = EventExecutor { _, event ->
            if (eventType.isInstance(event)) call(bean, function, event)
        }
        plugin.server.pluginManager.registerEvent(
            eventType, handle, info.priority, executor, plugin, info.ignoreCancelled,
        )
    }

    private fun call(bean: Any, function: KFunction<*>, event: Any) {
        val context = ErrorContext("${bean::class.simpleName}.${function.name}")
        if (function.isSuspend) {
            scope.launch(dispatcher(event), start = CoroutineStart.UNDISPATCHED) {
                try {
                    function.callSuspend(bean, event)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    val cause = (e as? InvocationTargetException)?.targetException ?: e
                    if (!onError(cause, context)) throw cause
                }
            }
            return
        }
        try {
            function.call(bean, event)
        } catch (e: InvocationTargetException) {
            if (!onError(e.targetException, context)) throw e.targetException
        }
    }
}
