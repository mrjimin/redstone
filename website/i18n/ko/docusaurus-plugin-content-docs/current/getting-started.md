---
sidebar_position: 2
title: 시작하기
---

# 시작하기

JDK 25와 Paper 26.3 서버가 필요해요.

## 1. 빌드 파일

```kotlin title="build.gradle.kts"
plugins {
    id("io.github.mrjimin.redstone") version "0.4.0"
}

group = "com.example"
version = "1.0.0"
```

Redstone Gradle 플러그인이 Kotlin, 저장소, Paper, Redstone을 추가하고 `plugin.yml`도 만들어 줘요.

## 2. 코드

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

## 3. 빌드

```bash
./gradlew build
```

`target/`의 jar를 서버의 `plugins/` 폴더에 복사하세요. 서버가 처음 켤 때 라이브러리를 내려받으므로 한 번은 인터넷이 필요해요.

## 옵션

모두 생략할 수 있어요.

```kotlin
redstone {
    pluginName = "MyPlugin"          // 기본값: 프로젝트 이름
    paper = "26.3"                   // paper-api와 api-version
    description = "My plugin"
    authors.add("me")
    depend("LuckPerms")
    softDepend("Vault")
    database()                       // redstone-database와 드라이버 추가
    server = "/path/to/test-server"  // ./gradlew deploy가 사용
}
```

- `./gradlew deploy`는 빌드한 뒤 jar를 테스트 서버에 복사해요.
- `database("sqlite")`처럼 적으면 그 드라이버만 내려받아요: `sqlite`, `mysql`, `mariadb`.
- 다른 라이브러리는 평소처럼 추가하세요. `implementation("group:name:version")`은 `plugin.yml`의 `libraries`에 자동으로 들어가요.
- `main`은 `@RedstoneApplication`에서 찾아요. 바꿀 때만 `main = "..."`을 적으세요.
- `src/main/resources/`에 `plugin.yml`을 직접 두면 자동 생성 대신 그 파일을 써요.
