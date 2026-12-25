---
sidebar_position: 1
title: Gradle 플러그인
---

# Gradle 플러그인

`io.github.mrjimin.redstone`은 Paper 플러그인 프로젝트를 구성해요. 빌드 설정, `paper-plugin.yml`, 서버가 내려받을 라이브러리를 맡아요.

```kotlin title="build.gradle.kts"
plugins {
    id("io.github.mrjimin.redstone") version "1.0.0"
}

group = "com.example"
version = "1.0.0"
```

플러그인은 [Gradle Plugin Portal](https://plugins.gradle.org/plugin/io.github.mrjimin.redstone)에 올라가 있어요.

## 자동으로 설정되는 것

- Kotlin과 Java, JDK 25 툴체인, `-parameters` 옵션
- Maven Central과 PaperMC 저장소
- `redstone-paper`, 컴파일용 `paper-api`

## 옵션

설정은 모두 `redstone { }` 하나에 적고, 모두 생략할 수 있어요.

```kotlin title="build.gradle.kts"
redstone {
    // paper-plugin.yml
    name = "MyPlugin"
    apiVersion = "26.3"
    description = "My plugin"
    authors.add("me")

    serverDependencies {
        register("LuckPerms")
        register("Vault") { required = false }
    }
    permissions {
        register("myplugin.reload") {
            description = "설정 다시 불러오기"
            default = "op"
        }
    }

    // application.yml 기본값
    language = "ko_kr"
    database(mysql) {
        host = "localhost"
        databaseName = "minecraft"
        poolSize = 10
    }

    // 개발
    server = "/path/to/test-server"
}
```

| 옵션 | 기본값 | 뜻 |
|---|---|---|
| `name` | 프로젝트 이름 | 플러그인 이름이자 jar 이름 |
| `version` | 프로젝트 버전 | 플러그인 버전이자 jar 버전 |
| `main` | `@RedstoneApplication` 클래스 | 메인 클래스 |
| `apiVersion` | `26.3` | `api-version`과 `paper-api` 버전 |
| `description`, `authors`, `website` | 없음 | 서버에서 보여 주는 정보 |
| `prefix` | 없음 | 로그에 쓰는 이름 |
| `load` | 서버 기본값 | `STARTUP` 또는 `POSTWORLD` |
| `provides` | 없음 | 이 플러그인이 대신하는 플러그인 이름 |
| `foliaSupported` | `false` | `folia-supported`만 적어요. 아직 Folia에서 동작하지 않아요 |
| `serverDependencies` | 없음 | 다른 플러그인 |
| `permissions` | 없음 | 이 플러그인의 권한 |
| `language` | `en_us` | 콘솔과 파일이 없는 언어의 기본 언어 |
| `useClientLocale` | `true` | 플레이어 게임 언어로 보여 줄지 |
| `database(...)` | 꺼짐 | DB 모듈 추가. 아래 참고 |
| `server` | 없음 | `deploy`가 쓰는 테스트 서버 폴더 |
| `test()` | 꺼짐 | [`redstone-test`](./testing.md)를 추가하고 플러그인 jar로 테스트해요 |

## database

```kotlin
database()                  // 드라이버 셋 다, 기본은 SQLite
database(sqlite, mariadb)   // 이 드라이버만, 첫 번째가 기본
database(mysql) { }         // 접속 기본값까지 지정
```

| 옵션 | 기본값 |
|---|---|
| `file` | `data.db` |
| `host`, `port` | `localhost`, `3306` |
| `databaseName`, `username` | `minecraft`, `root` |
| `poolSize` | `10` |
| `minimumIdle` | `poolSize`와 같음 |
| `connectionTimeout`, `maxLifetime` (초) | `30`, `1800` |
| `saveInterval`, `lockSeconds` (초) | `300`, `30` |
| `properties` | `properties.put("useSSL", "false")` |

비밀번호는 여기에 없어요. jar와 git에 남지 않도록 서버의 `application.yml`에 적어요.

### serverDependencies

| 옵션 | 기본값 | 뜻 |
|---|---|---|
| `required` | `true` | 반드시 설치되어야 해요 |
| `load` | `BEFORE` | `BEFORE`: 그 플러그인이 먼저, `AFTER`: 내 플러그인이 먼저, `OMIT`: 순서 없음 |
| `joinClasspath` | `true` | 그 플러그인의 클래스를 쓸 수 있어요 |

### permissions

| 옵션 | 기본값 | 뜻 |
|---|---|---|
| `description` | 없음 | 권한 설명 |
| `default` | 서버 기본값 | `"true"`, `"false"`, `"op"`, `"not op"` |
| `children` | 없음 | `children.put("other.permission", true)` |

## 명령

| 명령 | 결과 |
|---|---|
| `./gradlew build` | `target/<name>-<version>.jar` |
| `./gradlew deploy` | 빌드한 뒤 `<server>/plugins/`에 복사 |
| `./gradlew clean` | `build/`와 `target/` 삭제 |

`deploy`는 같은 플러그인의 다른 버전 jar를 지워요. 예를 들어 `Shop-0.2.0.jar`를 복사하면서 `Shop-0.1.0.jar`를 지워요.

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
    serverDependencies {
        register("Vault") { required = false }
    }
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

`paper-plugin.yml`을 직접 쓰려면 `src/main/resources/`에 두고 `loader` 줄을 남기세요. 이때 플러그인 정보 설정은 그 파일에 적용되지 않아요.

:::note
결과물은 [Paper 플러그인](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/)이에요. Paper에서 아직 실험 단계이고 Spigot에서는 동작하지 않아요.
:::

## 0.6에서 옮기기

| 0.6 | 1.0 |
|---|---|
| `paper { name = "X" }` | `redstone { name = "X" }` |
| `database("sqlite")` | `database(sqlite)` |

## 문제 해결

| 메시지 | 해결 |
|---|---|
| `No class is annotated with @RedstoneApplication` | 어노테이션을 붙이거나 `redstone { main }`을 지정하세요 |
| `More than one @RedstoneApplication class` | `redstone { main }`을 지정하세요 |
| `Set the test server folder` | `deploy` 전에 `server`를 지정하세요 |
| `redstone { }: ... use one of ...` | 메시지에 나온 값 중 하나로 바꾸세요 |
