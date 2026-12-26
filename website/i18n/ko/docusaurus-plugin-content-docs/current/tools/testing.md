---
sidebar_position: 3
title: 테스트
---

# 테스트

`redstone-test`는 가짜 서버([MockBukkit](https://github.com/MockBukkit/MockBukkit))에서 플러그인을 켜요. 마인크래프트를 열지 않고 명령어, 이벤트, 메시지, DB를 확인할 수 있어요.

## 설정

Gradle 블록에 한 줄을 넣으세요.

```kotlin title="build.gradle.kts"
redstone {
    test()
}
```

`redstone-test`, MockBukkit, [Kotlin Test](https://kotlinlang.org/api/core/kotlin-test/)와 서버가 내려받는 라이브러리가 추가되고, 테스트는 플러그인 jar로 실행돼요.

## 테스트 작성

`kotlin.test`의 `@Test`, `assertEquals`, `assertTrue` 등으로 작성해요.

```kotlin title="src/test/kotlin/.../AttendanceTest.kt"
import io.github.mrjimin.redstone.test.RedstoneTest
import io.github.mrjimin.redstone.test.TestServer
import kotlin.test.Test

@RedstoneTest(AttendancePlugin::class)
class AttendanceTest(private val server: TestServer) {
    @Test
    fun `하루에 한 번만`() {
        val player = server.addPlayer("jimin")

        player.command("출석")
        player.assertMessage("누적 1일")

        player.command("출석")
        player.assertMessage("이미 출석")
    }
}
```

`./gradlew test`로 실행해요. IntelliJ가 Gradle로 테스트를 실행하면(기본값) 테스트 옆의 초록 버튼도 돼요.

테스트마다 서버, 플러그인 폴더, DB가 새로 만들어져요. 테스트를 동시에 실행할 수는 없어요.

## TestServer

| 함수 | 하는 일 |
| --- | --- |
| `addPlayer(name, locale, op)` | 플레이어를 접속시켜요. `locale`을 안 주면 플러그인의 기본 언어예요 |
| `tick(ticks)` | 예약된 작업을 실행해요 |
| `console("shop reload")` | 콘솔로 명령어를 실행하고 받은 메시지를 돌려줘요 |
| `tickSeconds(n)` | n초 동안의 작업을 실행해요 |
| `bean<T>()` | 서비스 같은 플러그인의 bean을 가져와요 |
| `mock`, `plugin` | 그 밖의 일에 쓰는 MockBukkit 서버와 내 플러그인 |

## TestPlayer

| 함수 | 하는 일 |
| --- | --- |
| `command("상점 구매 3")` | 명령어를 실행해요 |
| `assertMessage("글자")` | 그 글자가 든 메시지가 나올 때까지 읽고, 1초 안에 없으면 실패해요 |
| `assertNoMessage()` | 메시지를 받았으면 실패해요 |
| `nextMessage()` | 다음 메시지(글자만), 없으면 `null` |
| `messages()` | 지금까지 받은 모든 메시지 |
| `grant("shop.reload")` | 권한을 줘요 |
| `menuTitle()`, `menuItem(slot)` | 열린 메뉴의 제목과 아이템 |
| `click(slot)` | 열린 메뉴의 칸을 클릭해요 |
| `quit()` | 서버에서 나가요 |
| `mock` | MockBukkit 플레이어 |

메시지는 색을 뺀 글자로 비교해요. 한 번 읽은 메시지는 사라져요.

## 메뉴와 권한

```kotlin
@Test
fun `상점에서 산다`() {
    val player = server.addPlayer("jimin")
    player.grant("shop.open")

    player.command("상점")
    assertEquals("상점", player.menuTitle())

    player.click(0)
    player.assertMessage("샀어요")
}
```

`./gradlew test`는 테스트마다 `PASSED`, `SKIPPED`, `FAILED`를 보여줘요.

## 데이터베이스

플러그인이 MySQL, MariaDB, PostgreSQL로 설정돼 있어도 테스트는 항상 SQLite를 써요. DB에 따라 다르게 동작하는 쿼리는 실제 서버에서 확인하세요.

## 한계

MockBukkit은 실제 서버가 아니에요. 아직 구현되지 않은 기능을 부르면 테스트가 실패가 아니라 **건너뜀(skipped)**으로 표시돼요. 로그를 확인하고 그 부분은 실제 서버에서 해보세요.
