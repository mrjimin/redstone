---
sidebar_position: 3
title: Scheduler and coroutines
---

# Scheduler and coroutines

```kotlin
@Component
class AnnounceTask(private val main: BukkitDispatcher) {

    @Scheduled(fixedDelay = 60, initialDelay = 10)
    suspend fun announce() {
        // background thread: database, files, network
        withContext(main) {
            // main thread: Bukkit API
        }
    }
}
```

- `fixedDelay` starts counting when the previous run ends, so runs never overlap.
- Times are real seconds, not ticks.
- An exception is logged and the task keeps running.

:::warning
Do not call the Bukkit API outside `withContext(main)`.
:::

## Injectable platform objects

You can use these in any constructor. Tasks in the scope are cancelled on disable.

| Type | Description |
|---|---|
| `JavaPlugin` | Your plugin |
| `CoroutineScope` | Background scope |
| `BukkitDispatcher` | Main thread dispatcher |
