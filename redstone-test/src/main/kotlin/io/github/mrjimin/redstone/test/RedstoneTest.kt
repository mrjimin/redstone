package io.github.mrjimin.redstone.test

import io.github.mrjimin.redstone.paper.RedstonePlugin
import org.junit.jupiter.api.extension.ExtendWith
import kotlin.reflect.KClass

/**
 * Starts [value] on a mock server before each test and stops it afterwards, with an empty plugin folder
 * and database. The test class gets the [TestServer] in its constructor or functions.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@ExtendWith(RedstoneTestExtension::class)
annotation class RedstoneTest(val value: KClass<out RedstonePlugin>)
