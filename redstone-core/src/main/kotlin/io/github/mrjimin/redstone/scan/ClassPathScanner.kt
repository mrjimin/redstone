package io.github.mrjimin.redstone.scan

import io.github.mrjimin.redstone.annotation.Component
import java.io.File
import java.util.jar.JarFile
import kotlin.reflect.KClass

internal object ClassPathScanner {
    fun scan(anchor: Class<*>, basePackages: List<String> = emptyList()): List<KClass<*>> {
        val prefixes = prefixes(anchor, basePackages)

        return classFiles(File(anchor.protectionDomain.codeSource.location.toURI()))
            .filter { name -> prefixes.any(name::startsWith) }
            .sorted()
            .mapNotNull { load(it.removeSuffix(".class").replace('/', '.'), anchor.classLoader) }
            .filter { !it.isAnnotation && isComponent(it) }
            .map { it.kotlin }
    }

    /** Classes and interfaces that carry [annotation] themselves. */
    fun annotated(anchor: Class<*>, basePackages: List<String>, annotation: Class<out Annotation>): List<Class<*>> {
        val prefixes = prefixes(anchor, basePackages)
        return classFiles(File(anchor.protectionDomain.codeSource.location.toURI()))
            .filter { name -> prefixes.any(name::startsWith) }
            .sorted()
            .mapNotNull { load(it.removeSuffix(".class").replace('/', '.'), anchor.classLoader) }
            .filter { it.isAnnotationPresent(annotation) }
    }

    /** The default package has no folder, so its prefix is empty. */
    private fun prefixes(anchor: Class<*>, basePackages: List<String>) =
        basePackages.ifEmpty { listOf(anchor.packageName) }
            .map { if (it.isEmpty()) "" else it.replace('.', '/') + "/" }

    fun autoConfigurations(anchor: Class<*>): List<KClass<*>> =
        listed(File(anchor.protectionDomain.codeSource.location.toURI()), "META-INF/redstone/autoconfig/")
            .mapNotNull { load(it, anchor.classLoader)?.kotlin }

    private fun listed(root: File, directory: String): List<String> =
        read(root, directory)
            .flatMap { it.lines() }
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .distinct()

    private fun read(root: File, directory: String): List<String> {
        if (root.isDirectory) {
            return File(root, directory).listFiles().orEmpty().sorted().map { it.readText() }
        }
        return JarFile(root).use { jar ->
            jar.entries().asSequence()
                .filter { !it.isDirectory && it.name.startsWith(directory) }
                .sortedBy { it.name }
                .map { entry -> jar.getInputStream(entry).use { it.readBytes().decodeToString() } }
                .toList()
        }
    }

    private fun load(name: String, loader: ClassLoader): Class<*>? =
        try {
            Class.forName(name, false, loader)
        } catch (_: NoClassDefFoundError) {
            null
        }

    private fun classFiles(root: File): List<String> {
        val names = if (root.isDirectory) {
            root.walk().filter { it.isFile }.map { it.relativeTo(root).invariantSeparatorsPath }.toList()
        } else {
            JarFile(root).use { jar -> jar.entries().asSequence().map { it.name }.toList() }
        }
        return names.filter { it.endsWith(".class") }
    }

    private fun isComponent(type: Class<*>, visited: MutableSet<Class<*>> = mutableSetOf()): Boolean =
        type.annotations.any {
            val annotation = it.annotationClass.java
            annotation == Component::class.java ||
                (visited.add(annotation) && isComponent(annotation, visited))
        }
}
