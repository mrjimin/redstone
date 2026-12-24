package io.github.mrjimin.example.home

import io.github.mrjimin.redstone.annotation.Service
import java.util.UUID

@Service
class HomeService(
    private val repository: HomeRepository,
    private val properties: HomeProperties,
) {
    val welcome get() = properties.welcome

    fun names(owner: UUID) = repository.find(owner)

    fun add(owner: UUID, name: String) = repository.add(owner, name, properties.maxHomes)
}
