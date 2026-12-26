package io.github.mrjimin.redstone.paper.data

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Renames a data file whose content moved to a database. */
internal fun File.retire() {
    if (isFile) Files.move(toPath(), resolveSibling("$name.migrated").toPath(), StandardCopyOption.REPLACE_EXISTING)
}
