package io.github.mrjimin.example.visit

import io.github.mrjimin.redstone.database.table.PlayerTable
import io.github.mrjimin.redstone.database.table.Table

@Table
object Visits : PlayerTable("visits") {
    val count = integer("count").default(0)
}
