---
sidebar_position: 8
title: 경제
---

# 경제

`Economy`를 주입받아 Vault나 VaultUnlocked를 통해 서버의 경제를 써요. Redstone이 돈을 저장하지는 않아요.

```kotlin
redstone {
    serverDependencies {
        register("Vault") { required = false }
    }
}
```

```kotlin
@Execute("buy")
fun buy(player: Player) {
    if (!economy.withdraw(player, 100.0)) return
    player.sendMessage(economy.format(economy.balance(player)))
}
```

Vault나 경제 플러그인이 없으면 `isAvailable`이 false이고, 나머지 함수는 예외를 던져요. Vault의 기존 `Economy` 서비스를 사용해요.
