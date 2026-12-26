package io.github.mrjimin.redstone.paper.annotation

import net.kyori.adventure.bossbar.BossBar

/** Shows the text of a [Lang] function as a boss bar that empties in [seconds]. */
@Target(AnnotationTarget.FUNCTION)
annotation class Bossbar(val seconds: Int = 5, val color: BossBar.Color = BossBar.Color.WHITE)
