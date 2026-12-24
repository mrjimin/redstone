package io.github.mrjimin.redstone.database.column

import org.bukkit.Bukkit
import org.bukkit.Location
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Table

/** A location. The world is null when it is not loaded at the time of reading. */
fun Table.location(name: String): Column<Location> =
    varchar(name, 255).transform(wrap = ::parseLocation, unwrap = ::formatLocation)

private fun formatLocation(location: Location): String {
    val world = requireNotNull(location.world) { "A location without a world cannot be saved" }
    return with(location) { "$x;$y;$z;$yaw;$pitch;${world.name}" }
}

private fun parseLocation(text: String): Location {
    val parts = text.split(';', limit = 6)
    val (x, y, z) = parts.take(3).map(String::toDouble)
    val (yaw, pitch) = parts.subList(3, 5).map(String::toFloat)
    return Location(Bukkit.getWorld(parts[5]), x, y, z, yaw, pitch)
}
