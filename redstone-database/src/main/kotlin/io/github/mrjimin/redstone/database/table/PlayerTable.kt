package io.github.mrjimin.redstone.database.table

import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable

/** One row per player. The primary key [id] is the UUID of the player, so DSL and DAO both work. */
abstract class PlayerTable(name: String) : UUIDTable(name, "player")
