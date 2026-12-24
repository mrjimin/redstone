package io.github.mrjimin.example

import io.github.mrjimin.redstone.annotation.RedstoneApplication
import io.github.mrjimin.redstone.exposed.annotation.EnableExposed
import io.github.mrjimin.redstone.paper.RedstonePlugin

@RedstoneApplication
@EnableExposed
class ExamplePlugin : RedstonePlugin()
