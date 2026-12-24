package io.github.mrjimin.example.visit

import io.github.mrjimin.redstone.exposed.annotation.ExposedTable
import org.jetbrains.exposed.v1.core.Table

@ExposedTable
object Visits : Table("visits") {
    val player = varchar("player", 36)
    val count = integer("count")

    override val primaryKey = PrimaryKey(player)
}
