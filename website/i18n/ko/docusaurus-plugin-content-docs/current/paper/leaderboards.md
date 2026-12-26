---
sidebar_position: 14
title: 리더보드와 쿨타임
---

# 리더보드

`Stats`는 플레이어의 값을 일간, 주간(월요일 시작), 월간, 전체 기간으로 세요.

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

이름에는 `a-z`, `0-9`, `_`, `-`를 써요. [스크립트](./scripts.md)에서는 `[addstat]`과 `stat`을 써요.

| 이 플러그인 안 | PlaceholderAPI, 외부 | 값 |
|---|---|---|
| `%stats_value_mined_daily%` | `%<plugin>_stats_value_mined_daily%` | 내 값 |
| `%stats_rank_mined_total%` | `%<plugin>_stats_rank_mined_total%` | 내 순위 |
| `%stats_top_mined_weekly_1_name%` | `%<plugin>_stats_top_mined_weekly_1_name%` | 1위 이름 |
| `%stats_top_mined_weekly_1_value%` | `%<plugin>_stats_top_mined_weekly_1_value%` | 1위 값 |

값은 이 서버의 `data/stats.tsv`에 1분마다, 그리고 서버가 꺼질 때 저장돼요. 프록시 뒤의 서버끼리는 공유하지 않아요.

# 쿨타임

`Cooldowns`는 대기 시간을 `data/cooldowns.tsv`에 저장해서 재시작해도 유지해요.

```kotlin
if (!cooldowns.tryUse(player, "daily-gift", Duration.ofDays(1))) return
```

명령어와 아이템의 `@Cooldown`, 스크립트의 `cooldown`도 이것을 써요.

[redstone-database](./database.md#통계와-쿨타임)를 쓰면 DB에 저장되고 서버끼리 공유돼요.
