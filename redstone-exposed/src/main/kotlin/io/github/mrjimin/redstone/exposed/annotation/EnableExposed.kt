package io.github.mrjimin.redstone.exposed.annotation

import io.github.mrjimin.redstone.annotation.Import
import io.github.mrjimin.redstone.exposed.DatabaseConfiguration
import io.github.mrjimin.redstone.exposed.DatabaseProperties
import io.github.mrjimin.redstone.exposed.ExposedTemplate
import io.github.mrjimin.redstone.exposed.player.PlayerDataListener

/** Adds a connection pool, an Exposed Database and an [ExposedTemplate] to the application. */
@Target(AnnotationTarget.CLASS)
@Import(DatabaseProperties::class, DatabaseConfiguration::class, ExposedTemplate::class, PlayerDataListener::class)
annotation class EnableExposed
