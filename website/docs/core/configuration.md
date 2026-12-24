---
sidebar_position: 3
title: Configuration properties
---

# Configuration properties

Bind a YAML section to a data class and inject it like any bean.

```yaml title="config.yml"
home:
  max-homes: 3
  prices:
    default: 100
    vip: 50
```

```kotlin
@ConfigurationProperties(prefix = "home")
data class HomeProperties(
    val maxHomes: Int = 3,                       // max-homes
    val prices: Map<String, Int> = emptyMap(),
)

@ConfigurationProperties(file = "messages.yml")
data class Messages(val welcome: String = "Hello")
```

## Supported types

`String`, `Int`, `Long`, `Double`, `Float`, `Boolean`, enum, `List`, `Set`, `Map<String, T>`, data class

## Rules

- If the file is missing, the copy bundled in the jar is written to the data folder.
- A missing key uses the Kotlin default value. Without a default the startup fails.
- A wrong type or a YAML syntax error also fails the startup.
