package io.github.mrjimin.redstone.paper.annotation

import io.github.mrjimin.redstone.annotation.Component

/** A bean that receives events through [Subscribe] functions. */
@Component
@Target(AnnotationTarget.CLASS)
annotation class Listener
