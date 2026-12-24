package io.github.mrjimin.redstone.database.table

import io.github.mrjimin.redstone.annotation.Component

/**
 * Creates the table and its new columns at startup.
 *
 * A file that also uses Exposed's `Table` class needs `import org.jetbrains.exposed.v1.core.Table as SqlTable`.
 */
@Component
@Target(AnnotationTarget.CLASS)
annotation class Table
