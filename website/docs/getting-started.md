---
sidebar_position: 2
title: Getting started
---

# Getting started

You need JDK 25 and a Paper 26.3 server.

## 1. Get the library

Until 0.1.0 is on Maven Central, publish it locally. After the release, skip this step and remove `mavenLocal()`.

```bash
git clone https://github.com/mrjimin/redstone.git
cd redstone
./gradlew publishToMavenLocal
```

## 2. Set up your plugin project

`gradle.properties`

```properties
kotlin.stdlib.default.dependency=false
```

`build.gradle.kts`

```kotlin
plugins {
    kotlin("jvm") version "2.4.21"
    id("com.gradleup.shadow") version "9.2.2"
}

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

kotlin { jvmToolchain(25) }

dependencies {
    implementation("io.github.mrjimin:redstone-paper:0.1.0")

    compileOnly(kotlin("stdlib"))
    compileOnly(kotlin("reflect"))
    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

tasks.build { dependsOn(tasks.shadowJar) }
```

## 3. `plugin.yml`

```yaml
name: MyPlugin
version: '1.0.0'
main: com.example.MyPlugin
api-version: '26.3'
libraries:
  - org.jetbrains.kotlin:kotlin-stdlib:2.4.21
  - org.jetbrains.kotlin:kotlin-reflect:2.4.21
  - org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.11.0
```

:::tip
The server downloads the listed libraries on the first start, so it needs internet access once.
:::

## 4. Write code

```kotlin
package com.example

@RedstoneApplication
class MyPlugin : RedstonePlugin()

@Component
class JoinListener : Listener {
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) = event.player.sendMessage("Welcome!")
}
```

Run `./gradlew build` and copy the `-all` jar from `build/libs/` to the `plugins/` folder.
