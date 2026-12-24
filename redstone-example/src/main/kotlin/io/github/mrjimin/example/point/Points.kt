package io.github.mrjimin.example.point

import io.github.mrjimin.redstone.exposed.annotation.ExposedTable
import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable

@ExposedTable
object Points : UUIDTable("points") {
    val amount = integer("amount")
}
