---
sidebar_position: 10
title: Asking players
---

# Asking players

Inject `Prompts` and wait for an answer in a `suspend` function.

```kotlin
@Execute("rename")
suspend fun rename(player: Player) {
    val name = prompts.ask(player, "home.ask-name") ?: return
    if (!prompts.confirm(player, "home.confirm-name")) return
    homes.rename(player, name)
}
```

`ask` takes the next chat message, which nobody else sees. It returns null when the player types `cancel` or `취소`, leaves or takes longer than 60 seconds. `confirm` opens a yes or no menu, and closing it means no.
