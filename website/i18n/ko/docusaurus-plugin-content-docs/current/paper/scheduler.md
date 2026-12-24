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
