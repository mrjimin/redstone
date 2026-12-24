package io.github.mrjimin.redstone.scan

import io.github.mrjimin.redstone.annotation.Component
import java.io.File
import java.util.jar.JarFile
import kotlin.reflect.KClass

internal object ClassPathScanner {
    fun scan(anchor: Class<*>, basePackages: List<String> = emptyList()): List<KClass<*>> {
        val prefixes = basePackages.ifEmpty { listOf(anchor.packageName) }
            .map { it.replace('.', '/') + "/" }

        return classFiles(File(anchor.protectionDomain.codeSource.location.toURI()))
            .filter { name -> prefixes.any(name::startsWith) }
            .sorted()
            .mapNotNull { load(it.removeSuffix(".class").replace('/', '.'), anchor.classLoader) }
            .filter { !it.isAnnotation && isComponent(it) }
            .map { it.kotlin }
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
