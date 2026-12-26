---
sidebar_position: 3
title: 스케줄러와 코루틴
---

# 스케줄러와 코루틴

```kotlin
@Component
class AnnounceTask(private val main: BukkitDispatcher) {

    @Scheduled(fixedDelay = 60, initialDelay = 10)
    suspend fun announce() {
        // 백그라운드 스레드: DB, 파일, 네트워크
        withContext(main) {
            // 메인 스레드: Bukkit API
        }
    }
}
```

- `fixedDelay`는 이전 실행이 끝난 뒤부터 세므로 실행이 겹치지 않아요.
- 시간은 틱이 아니라 실제 초예요.
- 예외가 나면 로그를 남기고 작업은 계속돼요.

:::warning
`withContext(main)` 밖에서는 Bukkit API를 호출하지 마세요.
:::

## 주입받을 수 있는 객체

어느 생성자에서든 받을 수 있어요. scope의 작업은 종료할 때 취소돼요.

| 타입 | 설명 |
|---|---|
| `JavaPlugin` | 플러그인 자신 |
| `CoroutineScope` | 백그라운드 scope |
| `BukkitDispatcher` | 메인 스레드 dispatcher |

## @Daily

```kotlin
@Daily("00:00", zone = "Asia/Seoul")
suspend fun resetAttendance() { }
```

서버가 꺼져 있을 때 지나간 시각은 실행하지 않아요.

## Folia (실험적)

`redstone { }`에 `foliaSupported = true`를 넣으세요. 명령어, 아이템, 플레이어 이벤트는 suspend 뒤에도 그 플레이어의 스레드에서 이어져요. 사이드바는 `redstone-nms`가 필요해요. 실제 Folia 서버에서는 아직 확인하지 않았어요.
