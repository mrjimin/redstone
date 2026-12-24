package io.github.mrjimin.example.home

import io.github.mrjimin.redstone.annotation.ConfigurationProperties

@ConfigurationProperties(prefix = "home")
data class HomeProperties(
    val maxHomes: Int = 3,
    val welcome: Boolean = true,
)
