---
sidebar_position: 1
title: Java
---

# Java

Redstone은 Kotlin으로 만들었고 Java에서도 쓸 수 있어요. 매개변수 이름이 남도록 컴파일 옵션 `-parameters`를 넣으세요.

```kotlin title="build.gradle.kts"
tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-parameters")
}
```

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

@Command(names = "shop")
public class ShopCommand {
    @Execute
    public void open(CommandSender sender) {}
}
```

:::note
Java로만 만든 플러그인도 `plugin.yml`에 Kotlin 라이브러리가 필요해요. Exposed를 쓰는 Repository는 Kotlin으로 작성하고 Java 클래스에 주입해서 쓰세요. suspend 함수는 Kotlin에서만 돼요.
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
