---
sidebar_position: 1
title: Java
---

# Java

Redstone은 Kotlin으로 만들었고 Java에서도 쓸 수 있어요. 같은 [Gradle 플러그인](../getting-started.md)을 쓰고 소스는 `src/main/java/`에 두세요.

```java
@RedstoneApplication
public class MyPlugin extends RedstonePlugin {}

@ConfigurationProperties(prefix = "shop")
public record ShopProperties(double tax, int maxItems) {}

@Service
public class ShopService {
    private final ShopProperties properties;

    public ShopService(ShopProperties properties) {
        this.properties = properties;
    }
}

@Command("shop")
public class ShopCommand {
    @Execute
    public void open(CommandSender sender) {}
}
```

:::note
Java로만 만든 플러그인도 같은 Gradle 플러그인을 써요. 필요한 Kotlin 라이브러리는 자동으로 추가돼요. Exposed를 쓰는 Repository는 Kotlin으로 작성하고 Java 클래스에 주입해서 쓰세요. suspend 함수는 Kotlin에서만 돼요.
:::

## 이벤트

```java
@Listener
public class JoinListener {
    @Subscribe(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {
        event.getPlayer().sendMessage("Welcome!");
    }
}
```
