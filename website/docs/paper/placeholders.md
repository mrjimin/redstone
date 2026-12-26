---
sidebar_position: 9
title: Placeholders
---

# Placeholders

`@Placeholder` adds PlaceholderAPI placeholders. The prefix is the plugin name in lowercase.

```kotlin
@Component
class ShopPlaceholders(private val points: PointRepository) {
    @Placeholder("points")          // %myplugin_points%
    fun points(player: Player) = points[player.uniqueId]?.amount

    @Placeholder("top")             // %myplugin_top_1%
    fun top(rank: String) = ranking(rank.toInt())
}
```

PlaceholderAPI is optional: the functions are unused without it. The functions cannot be `suspend`, so read from memory rather than the database.
