---
sidebar_position: 1
title: Gradle 플러그인
---

# Gradle 플러그인

`io.github.mrjimin.redstone`은 Paper 플러그인 프로젝트를 구성해요. 빌드 설정, `paper-plugin.yml`, 서버가 내려받을 라이브러리를 맡아요.

```kotlin title="build.gradle.kts"
plugins {
    id("io.github.mrjimin.redstone") version "0.5.0"
}

group = "com.example"
version = "1.0.0"
```

## 자동으로 설정되는 것

- Kotlin과 Java, JDK 25 툴체인, `-parameters` 옵션
- Maven Central과 PaperMC 저장소
- `redstone-paper`, 컴파일용 `paper-api`

## 옵션

```kotlin title="build.gradle.kts"
redstone {
    pluginName = "MyPlugin"
    main = "com.example.MyPlugin"
    paper = "26.3"
    description = "My plugin"
    authors.add("me")
    depend("LuckPerms")
    softDepend("Vault")
    database("sqlite")
    server = "/path/to/test-server"
}
```

| 옵션 | 기본값 | 뜻 |
|---|---|---|
| `pluginName` | 프로젝트 이름 | 플러그인 이름이자 jar 이름 |
| `main` | `@RedstoneApplication` 클래스 | 메인 클래스 |
| `paper` | `26.3` | `paper-api` 버전과 `api-version` |
| `description`, `authors` | 없음 | `paper-plugin.yml`에 적혀요 |
| `depend(...)` | 없음 | 반드시 설치되어야 하는 플러그인 |
| `softDepend(...)` | 없음 | 설치되어 있으면 쓰는 플러그인 |
| `database(...)` | 꺼짐 | `redstone-database` 추가. 드라이버는 `sqlite`, `mysql`, `mariadb`이고 생략하면 셋 다 |
| `server` | 없음 | `deploy`가 쓰는 테스트 서버 폴더 |

## 명령

| 명령 | 결과 |
|---|---|
| `./gradlew build` | `target/<pluginName>-<version>.jar` |
| `./gradlew deploy` | 빌드한 뒤 `<server>/plugins/`에 복사 |
| `./gradlew clean` | `build/`와 `target/` 삭제 |

`deploy`는 이전 버전을 지우지 않아요. 버전을 바꾸면 서버의 옛 jar를 직접 지우세요.

## 의존성

| 이렇게 적으면 | 이렇게 돼요 |
|---|---|
| `implementation("group:name:version")` | 서버가 켜질 때 내려받아요 |
| `implementation(project(":module"))` | jar 안에 합쳐요 |
| `compileOnly(...)` | 컴파일에만 써요. 다른 플러그인이나 서버가 제공해야 해요 |

서버는 라이브러리를 Maven Central에서만 내려받아요. 다른 저장소에만 있는 라이브러리는 이 방식으로 받을 수 없어요.

다른 플러그인의 API는 저장소와 함께 `compileOnly`로 적으세요.

```kotlin title="build.gradle.kts"
redstone {
    softDepend("Vault")
}

repositories {
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
}
```

## 만들어지는 파일

```yaml title="paper-plugin.yml"
name: 'MyPlugin'
version: '1.0.0'
main: 'com.example.MyPlugin'
loader: 'io.github.mrjimin.redstone.paper.loader.RedstoneLoader'
api-version: '26.3'
dependencies:
  server:
    'Vault':
      load: BEFORE
      required: false
      join-classpath: true
```

jar에는 `redstone-libraries.txt`도 들어가요. 서버가 켜질 때 `RedstoneLoader`가 이 목록을 읽고 라이브러리를 내려받아요.

`paper-plugin.yml`을 직접 쓰려면 `src/main/resources/`에 두고 `loader` 줄을 남기세요. 이때 그 파일에 해당하는 `redstone` 옵션은 무시돼요.

:::note
결과물은 [Paper 플러그인](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/)이에요. Paper에서 아직 실험 단계이고 Spigot에서는 동작하지 않아요.
:::

## 문제 해결

| 메시지 | 해결 |
|---|---|
| `No class is annotated with @RedstoneApplication` | 어노테이션을 붙이거나 `main`을 지정하세요 |
| `More than one @RedstoneApplication class` | `main`을 지정하세요 |
| `Set the test server folder` | `deploy` 전에 `server`를 지정하세요 |
| `Unknown database driver` | `sqlite`, `mysql`, `mariadb` 중에서 쓰세요 |
