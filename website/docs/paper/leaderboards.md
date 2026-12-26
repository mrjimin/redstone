---
sidebar_position: 14
title: Leaderboards and cooldowns
---

# Leaderboards

`Stats` counts values of players for a day, a week (from Monday), a month and all time.

```kotlin
@Listener
class MiningListener(private val stats: Stats) {
    @Subscribe(priority = EventPriority.MONITOR)
    fun onBreak(event: BlockBreakEvent) {
        if (!event.isCancelled) stats.add(event.player, "mined")
    }
}

stats.top("mined", StatPeriod.WEEKLY, 10)
stats.rank(player, "mined")
```

A name is made of `a-z`, `0-9`, `_` and `-`. In [scripts](./scripts.md), use `[addstat]` and `stat`.

| This plugin | PlaceholderAPI, outside | Value |
|---|---|---|
| `%stats_value_mined_daily%` | `%<plugin>_stats_value_mined_daily%` | Own value |
| `%stats_rank_mined_total%` | `%<plugin>_stats_rank_mined_total%` | Own place |
| `%stats_top_mined_weekly_1_name%` | `%<plugin>_stats_top_mined_weekly_1_name%` | Name at place 1 |
| `%stats_top_mined_weekly_1_value%` | `%<plugin>_stats_top_mined_weekly_1_value%` | Value at place 1 |

Values are saved in `data/stats.tsv` of this server, every minute and when the server stops. Servers behind a proxy do not share them.

# Cooldowns

`Cooldowns` remembers waiting times over restarts, in `data/cooldowns.tsv`.

```kotlin
if (!cooldowns.tryUse(player, "daily-gift", Duration.ofDays(1))) return
```

`@Cooldown` of commands and items, and `cooldown` of scripts, use it too.

With [redstone-database](./database.md#statistics-and-cooldowns) they are saved in the database and shared by servers.
