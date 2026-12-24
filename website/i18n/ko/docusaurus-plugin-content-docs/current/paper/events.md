---
sidebar_position: 2
title: 이벤트
---

# 이벤트

`@Listener` 빈의 `@Subscribe` 함수가 이벤트를 받아요. 받을 이벤트는 파라미터 타입으로 정해져요. Bukkit의 `Listener` 인터페이스는 쓰지 않아요.

```kotlin
@Listener
class JoinListener(private val greetings: GreetingService) {

    @Subscribe(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onJoin(event: PlayerJoinEvent) {
        event.player.sendMessage(greetings.greet(event.player.name))
    }
}
```

## suspend

`suspend` 함수는 첫 중단 지점까지 이벤트를 호출한 스레드에서 실행되고, 그 뒤에는 메인 스레드에서 이어져요. **이벤트 취소는 중단되기 전에 해야 해요.**

```kotlin
@Subscribe
suspend fun onJoin(event: PlayerJoinEvent) {
    val rank = withContext(Dispatchers.IO) { ranks.find(event.player.uniqueId) }
    event.player.sendMessage(rank)
}
```
