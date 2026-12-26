---
sidebar_position: 10
title: 입력창과 확인창
---

# 입력창과 확인창

`Prompts`를 주입받아 `suspend` 함수에서 답을 기다려요.

```kotlin
@Execute("rename")
suspend fun rename(player: Player) {
    val name = prompts.ask(player, "home.ask-name") ?: return
    if (!prompts.confirm(player, "home.confirm-name")) return
    homes.rename(player, name)
}
```

`ask`는 다음 채팅 한 줄을 받고, 그 채팅은 다른 사람에게 안 보여요. `cancel`이나 `취소`를 입력하거나, 나가거나, 60초가 지나면 null이에요. `confirm`은 예/아니오 메뉴를 열고, 닫으면 아니오예요.
