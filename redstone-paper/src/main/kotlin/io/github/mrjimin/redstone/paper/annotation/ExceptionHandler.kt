package io.github.mrjimin.redstone.paper.annotation

/**
 * Handles errors thrown by commands, event subscribers and scheduled tasks.
 *
 * The first parameter selects the exception type. An optional second parameter receives an
 * [io.github.mrjimin.redstone.paper.error.ErrorContext]. The closest type wins.
 */
@Target(AnnotationTarget.FUNCTION)
annotation class ExceptionHandler
