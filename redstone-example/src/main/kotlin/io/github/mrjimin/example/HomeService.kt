package io.github.mrjimin.example

import io.github.mrjimin.redstone.annotations.Service

@Service
class HomeService {
    private val homes = mutableListOf("기지", "농장")

    fun names(): List<String> = homes
    fun add(name: String) = name !in homes && homes.add(name)
}