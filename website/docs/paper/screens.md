---
sidebar_position: 11
title: Screens
---

# Screens

Annotate `@Lang` functions to choose where the text appears. Inject `Screens` to show components directly, and [`Sidebars`](sidebar.md) for a sidebar that redraws every second.

```kotlin
@Lang("shop")
interface ShopLang {
    @ActionBar fun bought(player: Player, item: String)
    @Title fun welcome(player: Player)               // two lines: title and subtitle
    @Bossbar(seconds = 10) fun event(player: Player)
}
```

```kotlin
sidebars.show(player, "&6Shop") { listOf("&7Name: &f${it.name}") }
sidebars.hide(player)
```
