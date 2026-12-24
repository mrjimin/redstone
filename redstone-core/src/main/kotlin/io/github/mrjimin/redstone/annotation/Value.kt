package io.github.mrjimin.redstone.annotation

/** Injects a property of application.yml, such as `shop.tax` or `shop.tax:0.1` with a default. */
@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Value(val value: String)
