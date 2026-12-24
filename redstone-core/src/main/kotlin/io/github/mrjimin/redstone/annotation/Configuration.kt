package io.github.mrjimin.redstone.annotation

@Component
@Target(AnnotationTarget.CLASS)
annotation class Configuration(
    val path: String = "",
    val file: String = "config.yml",
)