---
sidebar_position: 2
title: 시작하기
---

# 시작하기

JDK 25와 Paper 26.3 서버가 필요해요.

## 1. 라이브러리 준비

0.1.0이 Maven Central에 배포되기 전에는 로컬에 먼저 배포하세요. 배포된 뒤에는 이 단계와 `mavenLocal()`이 필요 없어요.

```bash
git clone https://github.com/mrjimin/redstone.git
cd redstone
./gradlew publishToMavenLocal
```

## 2. 플러그인 프로젝트 설정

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
서버는 처음 켤 때 목록의 라이브러리를 내려받아요. 이때 한 번은 인터넷이 필요해요.
:::

## 4. 코드 작성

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

`./gradlew build`를 실행하고 `build/libs/`의 `-all` jar를 `plugins/` 폴더에 복사하세요.
