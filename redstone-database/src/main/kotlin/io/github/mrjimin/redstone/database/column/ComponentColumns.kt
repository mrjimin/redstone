package io.github.mrjimin.redstone.database.column

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Table

/** A chat component with its colors and events, such as a nickname. */
fun Table.component(name: String): Column<Component> =
    text(name).transform(
        wrap = { GsonComponentSerializer.gson().deserialize(it) },
        unwrap = { GsonComponentSerializer.gson().serialize(it) },
    )
