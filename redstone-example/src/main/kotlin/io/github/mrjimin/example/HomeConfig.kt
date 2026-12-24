package io.github.mrjimin.example

import io.github.mrjimin.redstone.annotation.Configuration

@Configuration("home")
data class HomeConfig(
    val maxHomes: Int = 3,
    val defaults: List<String> = emptyList()
)