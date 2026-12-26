package io.github.mrjimin.redstone.paper.data

import io.github.mrjimin.redstone.paper.applicationClass
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.bukkit.plugin.Plugin
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.jar.JarFile
import java.util.logging.Level
import java.util.logging.Logger

/** A crash while writing leaves the old file as it was. */
internal fun writeAtomically(file: File, text: String) {
    file.absoluteFile.parentFile.mkdirs()
    val temporary = File(file.absolutePath + ".tmp")
    temporary.writeText(text)
    try {
        Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    } catch (e: AtomicMoveNotSupportedException) {
        Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }
}

internal fun CoroutineScope.saveEveryMinute(logger: Logger, save: () -> Unit) {
    launch(Dispatchers.IO) {
        while (isActive) {
            delay(60_000)
            runCatching(save).onFailure { logger.log(Level.SEVERE, "Failed to save data", it) }
        }
    }
}

/** The YAML files of [folder] and its subfolders inside the plugin jar, such as `items/tools.yml`. */
internal fun bundledYaml(plugin: Plugin, folder: String): List<String> {
    val root = File(applicationClass(plugin.javaClass).protectionDomain.codeSource.location.toURI())
    if (root.isDirectory) {
        return File(root, folder).walk().filter { it.isFile && it.extension == "yml" }
            .map { it.relativeTo(root).invariantSeparatorsPath }.toList()
    }
    return JarFile(root).use { jar ->
        jar.entries().asSequence().map { it.name }.filter { it.startsWith("$folder/") && it.endsWith(".yml") }.toList()
    }
}
