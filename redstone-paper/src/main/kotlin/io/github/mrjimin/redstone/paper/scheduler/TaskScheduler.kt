package io.github.mrjimin.redstone.paper.scheduler

import io.github.mrjimin.redstone.paper.scheduler.annotation.Scheduled
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.reflect.InvocationTargetException
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.reflect.KFunction
import kotlin.reflect.full.callSuspend
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.jvm.isAccessible
import kotlin.time.Duration.Companion.seconds

internal class TaskScheduler(
    private val scope: CoroutineScope,
    private val logger: Logger,
) {
    fun schedule(components: List<Any>) {
        components.forEach { component ->
            component::class.memberFunctions.forEach { function ->
                val info = function.findAnnotation<Scheduled>() ?: return@forEach
                start(component, function, info)
            }
        }
    }

    private fun start(component: Any, function: KFunction<*>, info: Scheduled) {
        val name = "${component::class.simpleName}.${function.name}"
        require(function.isSuspend) { "$name: suspend 함수여야 해요" }
        require(function.parameters.size == 1) { "$name: 파라미터는 없어야 해요" }
        require(info.every > 0) { "$name: every는 1 이상이어야 해요" }
        function.isAccessible = true

        scope.launch {
            delay(info.delay.seconds)
            while (true) {
                run(name) { function.callSuspend(component) }
                delay(info.every.seconds)
            }
        }
    }

    private suspend fun run(name: String, task: suspend () -> Unit) {
        try {
            task()
        } catch (e: Exception) {
            val cause = (e as? InvocationTargetException)?.targetException ?: e
            if (cause is CancellationException) throw cause
            logger.log(Level.SEVERE, "작업 실패: $name", cause)
        }
    }
}