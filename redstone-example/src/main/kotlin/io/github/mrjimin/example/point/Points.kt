package io.github.mrjimin.example.point

import io.github.mrjimin.redstone.database.table.PlayerTable
import io.github.mrjimin.redstone.database.table.Table

@Table
object Points : PlayerTable("points") {
    val amount = integer("amount").default(0)
}
