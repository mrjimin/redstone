---
sidebar_position: 2
title: Events
---

# Events

A `@Subscribe` function of a `@Listener` bean receives events. The parameter type selects the event. Bukkit's `Listener` interface is not used.

```kotlin
@Listener
class JoinListener(private val greetings: GreetingService) {

    @Subscribe(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onJoin(event: PlayerJoinEvent) {
        event.player.sendMessage(greetings.greet(event.player.name))
    }
}
```

## Suspend

A `suspend` function runs on the calling thread until it first suspends, then continues on the main thread. **Cancel the event before that.**

```kotlin
@Subscribe
suspend fun onJoin(event: PlayerJoinEvent) {
    val rank = withContext(Dispatchers.IO) { ranks.find(event.player.uniqueId) }
    event.player.sendMessage(rank)
}
```
