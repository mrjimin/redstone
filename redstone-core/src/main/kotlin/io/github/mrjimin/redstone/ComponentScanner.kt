package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotations.Component
import java.io.File
import java.util.jar.JarFile
import kotlin.reflect.KClass

object ComponentScanner {
    fun scan(anchor: Class<*>): List<KClass<*>> {
        val root = File(anchor.protectionDomain.codeSource.location.toURI())
        val path = anchor.packageName.replace('.', '/') + "/"

        val names = if (root.isDirectory) {
            root.walk()
                .filter { it.isFile }
                .map { it.relativeTo(root).invariantSeparatorsPath }
                .toList()
        } else {
            JarFile(root).use { jar -> jar.entries().asSequence().map { it.name }.toList() }
        }

        return names
            .asSequence()
            .filter { it.startsWith(path) && it.endsWith(".class") }
            .map { it.removeSuffix(".class").replace('/', '.') }
            .map { Class.forName(it, false, anchor.classLoader) }
            .filter { !it.isAnnotation && isComponent(it) }
            .map { it.kotlin }
            .toList()
    }

    private fun isComponent(type: Class<*>, visited: MutableSet<Class<*>> = mutableSetOf()): Boolean =
        type.annotations.any {
            val annotation = it.annotationClass.java
            annotation == Component::class.java ||
                    (visited.add(annotation) && isComponent(annotation, visited))
        }
}