package io.github.mrjimin.redstone.beans

import io.github.mrjimin.redstone.RedstoneException
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.full.primaryConstructor

/** The Kotlin primary constructor, or the only constructor of a Java class. */
internal fun <T : Any> constructorOf(type: KClass<T>): KFunction<T> =
    type.primaryConstructor
        ?: type.constructors.singleOrNull()
        ?: throw RedstoneException("${type.simpleName} needs exactly one constructor")
