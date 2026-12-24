---
sidebar_position: 2
title: 이벤트
---

# 이벤트

Bukkit의 기본 리스너를 그대로 써요. `Listener`를 구현한 빈은 자동으로 등록돼요.

```kotlin
@Component
class JoinListener(private val greetings: GreetingService) : Listener {

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        event.player.sendMessage(greetings.greet(event.player.name))
    }
}
```
