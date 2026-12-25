package io.github.mrjimin.redstone.test

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer

internal fun Component.plain(): String = PlainTextComponentSerializer.plainText().serialize(this)
