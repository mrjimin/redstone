package io.github.mrjimin.redstone.context

import io.github.mrjimin.redstone.beans.BeanFactory
import io.github.mrjimin.redstone.config.ConfigSource
import io.github.mrjimin.redstone.scan.ClassPathScanner
import kotlin.reflect.KClass

/** Redstone's ApplicationContext: register, refresh, use, close. */
class RedstoneContext(
    configSource: ConfigSource = ConfigSource { emptyMap() },
    classLoader: ClassLoader = RedstoneContext::class.java.classLoader,
) : AutoCloseable {
    private val factory = BeanFactory()
    private val reader = BeanDefinitionReader(factory, configSource, classLoader)
    private var refreshed = false

    init {
        factory.addSingleton("redstoneReloader", Reloader(::reload))
    }

    /** See [Reloader]. */
    fun reload() {
        reader.reload()
        beans().filterIsInstance<Reloadable>().forEach(Reloadable::onReload)
    }

    fun register(vararg types: KClass<*>) {
        checkOpen()
        types.forEach(reader::read)
    }

    fun importFrom(source: KClass<*>) {
        checkOpen()
        reader.readImports(source)
    }

    fun registerSingleton(instance: Any, name: String = instance.javaClass.simpleName) {
        checkOpen()
        factory.addSingleton(name.replaceFirstChar { it.lowercase() }, instance)
    }

    fun scan(anchor: Class<*>, vararg basePackages: String) {
        register(*ClassPathScanner.scan(anchor, basePackages.toList()).toTypedArray())
    }

    /** Types of the application, including interfaces, that carry [annotation]. */
    fun findAnnotated(anchor: Class<*>, annotation: KClass<out Annotation>, vararg basePackages: String): List<Class<*>> =
        ClassPathScanner.annotated(anchor, basePackages.toList(), annotation.java)

    val environment: Environment get() = reader.environment

    /** Registers the auto-configurations found in the jar of [anchor]. Call after [scan]. */
    fun loadAutoConfigurations(anchor: Class<*>, vararg exclude: KClass<*>) {
        register(*ClassPathScanner.autoConfigurations(anchor).filter { it !in exclude }.toTypedArray())
    }

    fun refresh() {
        checkOpen()
        refreshed = true
        try {
            factory.createAll()
        } catch (e: Throwable) {
            close { _, error -> e.addSuppressed(error) }
            throw e
        }
    }

    fun <T : Any> get(type: KClass<T>, name: String? = null): T =
        type.javaObjectType.cast(factory.get(type.javaObjectType, name))

    inline fun <reified T : Any> get(name: String? = null): T = get(T::class, name)

    fun <T : Any> getAll(type: KClass<T>): List<T> =
        factory.getAll(type.javaObjectType).map { type.javaObjectType.cast(it) }

    fun beans(): List<Any> = factory.managedBeans()

    fun close(onError: (Any, Throwable) -> Unit) = factory.destroy(onError)

    override fun close() = close { _, error -> throw error }

    private fun checkOpen() = check(!refreshed) { "Cannot register after refresh()" }
}
