---
sidebar_position: 8
title: Economy
---

# Economy

Inject `Economy` to use the economy of the server through Vault or VaultUnlocked. Redstone does not store money.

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

`isAvailable` is false without Vault or an economy plugin, and the other functions throw then. The legacy `Economy` service of Vault is used.
