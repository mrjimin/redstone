---
sidebar_position: 2
title: Getting started
---

# Getting started

You need JDK 25 and a Paper 26.3 server.

## 1. Build file

```kotlin title="build.gradle.kts"
plugins {
    id("io.github.mrjimin.redstone") version "1.0.0"
}

group = "com.example"
version = "1.0.0"
```

The Redstone Gradle plugin adds Kotlin, the repositories, Paper and Redstone, and writes `paper-plugin.yml` and the library loader for you.

## 2. Code

```kotlin title="src/main/kotlin/com/example/MyPlugin.kt"
package com.example

@RedstoneApplication
class MyPlugin : RedstonePlugin()

@Listener
class JoinListener {
    @Subscribe
    fun onJoin(event: PlayerJoinEvent) = event.player.sendMessage("Welcome!")
}
```

## 3. Build

```bash
./gradlew build
```

Copy the jar from `target/` to the server's `plugins/` folder. The server downloads the libraries on the first start, so it needs internet access once.

## Options

See [Gradle plugin](tools/gradle.md) for tasks, dependencies and troubleshooting.

Every line is optional.

```kotlin
redstone {
    name = "MyPlugin"                // default: project name
    language = "ko_kr"               // default language
    database(sqlite)                 // when you use a database
    server = "/path/to/test-server"  // used by ./gradlew deploy

    serverDependencies {
        register("Vault") { required = false }
    }
}
```

- `./gradlew deploy` builds and copies the jar into the test server.
- `language` and `database` are defaults of `application.yml`. The server owner can change them.
- Other libraries are added as usual with `implementation(...)`.
- `main` is found from `@RedstoneApplication`. Set `main = "..."` only to override it.
- A `paper-plugin.yml` in `src/main/resources/` replaces the generated one. Keep `loader: io.github.mrjimin.redstone.paper.loader.RedstoneLoader` in it.

:::note
This makes a [Paper plugin](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/), which Paper still marks as experimental. It does not run on Spigot.
:::
