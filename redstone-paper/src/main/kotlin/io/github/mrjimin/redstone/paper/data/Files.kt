package io.github.mrjimin.redstone.paper.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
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
