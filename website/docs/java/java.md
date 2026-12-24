---
sidebar_position: 1
title: Java
---

# Java

Redstone is written in Kotlin and works with Java. Add the `-parameters` compiler flag so that parameter names are kept.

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
Plugins written only in Java still need the Kotlin libraries in `plugin.yml`. Repositories that use Exposed are written in Kotlin and can be injected into Java classes. Suspend functions are Kotlin only.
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
