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

## @Daily

```kotlin
@Daily("00:00", zone = "Asia/Seoul")
suspend fun resetAttendance() { }
```

A time that passes while the server is off is skipped.

## Folia (experimental)

Set `foliaSupported = true` in `redstone { }`. Commands, item and player events continue on the thread of the player after suspending. Sidebars need `redstone-nms`. It has not been tested on a Folia server.
