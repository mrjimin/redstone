---
sidebar_position: 2
title: Events
---

# Events

Redstone uses the standard Bukkit listener. A bean that implements `Listener` is registered automatically.

```kotlin
@Component
class JoinListener(private val greetings: GreetingService) : Listener {

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        event.player.sendMessage(greetings.greet(event.player.name))
    }
}
```
