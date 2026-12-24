package io.github.mrjimin.example

import io.github.mrjimin.redstone.annotation.Service

@Service
class HomeService(
    private val config: HomeConfig
) {
    private val homes = config.defaults.toMutableList()

    fun names(): List<String> = homes

    fun add(name: String) =
        homes.size < config.maxHomes && name !in homes && homes.add(name)
}