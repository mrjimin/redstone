---
sidebar_position: 1
title: Java
---

# Java

Redstone is written in Kotlin and works with Java. Use the same [Gradle plugin](../getting-started.md) and put your sources in `src/main/java/`.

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
Plugins written only in Java use the same Gradle plugin, which adds the Kotlin libraries they need. Repositories that use Exposed are written in Kotlin and can be injected into Java classes. Suspend functions are Kotlin only.
:::

## Events

```java
@Listener
public class JoinListener {
    @Subscribe(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {
        event.getPlayer().sendMessage("Welcome!");
    }
}
```
