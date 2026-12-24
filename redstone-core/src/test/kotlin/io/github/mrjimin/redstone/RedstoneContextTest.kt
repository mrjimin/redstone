package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotation.*
import io.github.mrjimin.redstone.config.ConfigSource
import io.github.mrjimin.redstone.context.Condition
import io.github.mrjimin.redstone.context.ConditionContext
import io.github.mrjimin.redstone.context.RedstoneContext
import kotlin.reflect.KAnnotatedElement
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private val log = mutableListOf<String>()

private interface Storage
@Repository
@Primary
private class FileStorage : Storage

@Repository
private class MemoryStorage : Storage

@Service
private class HomeService(
    val storage: Storage,
    val all: List<Storage>,
    @Qualifier("memoryStorage") val memory: Storage,
    val properties: HomeProperties,
) {
    @PostConstruct private fun init() { log += "start" }
    @PreDestroy private fun stop() { log += "stop" }
}

@ConfigurationProperties("game.home")
private data class HomeProperties(val maxHomes: Int = 3, val prices: Map<String, Int> = emptyMap())

private class Resource(val owner: HomeService) : AutoCloseable {
    override fun close() { log += "closed" }
}

@Configuration
private class AppConfig {
    @Bean fun resource(service: HomeService) = Resource(service)
}

@Component
private class A(val b: B)

@Component
private class B(val a: A)

private class Never : Condition {
    override fun matches(context: ConditionContext, element: KAnnotatedElement) = false
}

@Component
@Conditional(Never::class)
private class Skipped

private class Imported

@Import(Imported::class)
private class Importing

private object Singleton

class RedstoneContextTest {
    @Test
    fun registersPrivateObject() {
        val context = RedstoneContext()
        context.register(Singleton::class)
        context.refresh()

        assertEquals(Singleton, context.get<Singleton>())
    }

    @Test
    fun registersImportedClasses() {
        val context = RedstoneContext()
        context.importFrom(Importing::class)
        context.refresh()

        assertEquals(1, context.getAll(Imported::class).size)
    }

    @Test
    fun skipsUnmatchedCondition() {
        val context = RedstoneContext()
        context.register(Skipped::class)
        context.refresh()

        assertEquals(emptyList<Skipped>(), context.getAll(Skipped::class))
    }

    @Test
    fun injectsAndRunsLifecycle() {
        log.clear()
        val source = ConfigSource { mapOf("game" to mapOf("home" to mapOf("max-homes" to 5, "prices" to mapOf("a" to 1)))) }
        val context = RedstoneContext(source)
        context.register(AppConfig::class, HomeService::class, FileStorage::class, MemoryStorage::class, HomeProperties::class)
        context.refresh()

        val service = context.get<HomeService>()
        assertEquals(FileStorage::class, service.storage::class)
        assertEquals(MemoryStorage::class, service.memory::class)
        assertEquals(2, service.all.size)
        assertEquals(HomeProperties(5, mapOf("a" to 1)), service.properties)

        context.close()
        assertEquals(listOf("start", "closed", "stop"), log)
    }

    @Test
    fun reportsCircularReference() {
        val context = RedstoneContext()
        context.register(A::class, B::class)

        val error = assertFailsWith<RedstoneException> { context.refresh() }
        assertContains(error.message!!, "a -> b -> a")
    }
}
