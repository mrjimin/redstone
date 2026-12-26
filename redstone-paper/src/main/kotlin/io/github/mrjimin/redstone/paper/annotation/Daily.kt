package io.github.mrjimin.redstone.paper.annotation

/**
 * Runs a suspend function every day at [time], such as `"00:00"`, in the [zone] of the server or
 * one such as `"Asia/Seoul"`. A time that passes while the server is off is skipped.
 */
@Target(AnnotationTarget.FUNCTION)
annotation class Daily(val time: String, val zone: String = "")
