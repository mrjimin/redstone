package io.github.mrjimin.redstone.annotation

@Component
@Target(AnnotationTarget.CLASS)
annotation class ConfigurationProperties(
    val prefix: String = "",
    val file: String = "application.yml",
)
