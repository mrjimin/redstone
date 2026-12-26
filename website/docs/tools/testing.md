---
sidebar_position: 3
title: Testing
---

# Testing

`redstone-test` starts your plugin on a mock server ([MockBukkit](https://github.com/MockBukkit/MockBukkit)), so you can check commands, events, messages and the database without opening Minecraft.

## Set up

Add one line to the Gradle block:

```kotlin title="build.gradle.kts"
redstone {
    test()
}
```

This adds `redstone-test`, MockBukkit, [Kotlin Test](https://kotlinlang.org/api/core/kotlin-test/) and the libraries the server would download, and runs the tests against the plugin jar.

## Write a test

Write tests with `kotlin.test`: `@Test`, `assertEquals`, `assertTrue` and the rest.

```kotlin title="src/test/kotlin/.../AttendanceTest.kt"
import io.github.mrjimin.redstone.test.RedstoneTest
import io.github.mrjimin.redstone.test.TestServer
import kotlin.test.Test

@RedstoneTest(AttendancePlugin::class)
class AttendanceTest(private val server: TestServer) {
    @Test
    fun `once a day`() {
        val player = server.addPlayer("jimin")

        player.command("attend")
        player.assertMessage("1 day")

        player.command("attend")
        player.assertMessage("already")
    }
}
```

Run it with `./gradlew test`, or with the green button next to the test in IntelliJ when IntelliJ runs tests with Gradle (the default).

Each test gets a new server, plugin folder and database. Tests cannot run in parallel.

## TestServer

| Function | Does |
| --- | --- |
| `addPlayer(name, locale, op)` | joins a player; `locale` is the default language of the plugin unless given |
| `tick(ticks)` | runs scheduled tasks |
| `console("shop reload")` | runs a command as the console and returns its messages |
| `tickSeconds(n)` | runs the tasks of n seconds |
| `bean<T>()` | a bean of your plugin, such as a service |
| `mock`, `plugin` | the MockBukkit server and your plugin, for everything else |

## TestPlayer

| Function | Does |
| --- | --- |
| `command("shop buy 3")` | runs a command |
| `assertMessage("text")` | reads messages until one contains the text, or fails after a second |
| `assertNoMessage()` | fails if the player received a message |
| `nextMessage()` | the next message as plain text, or `null` |
| `messages()` | every message received so far |
| `grant("shop.reload")` | gives a permission |
| `menuTitle()`, `menuItem(slot)` | the title and an item of the open menu |
| `click(slot)` | clicks a slot of the open menu |
| `quit()` | leaves the server |
| `mock` | the MockBukkit player |

Messages are compared without colors. A message that was read is gone.

## Menus and permissions

```kotlin
@Test
fun `buys from the shop`() {
    val player = server.addPlayer("jimin")
    player.grant("shop.open")

    player.command("shop")
    assertEquals("Shop", player.menuTitle())

    player.click(0)
    player.assertMessage("Bought")
}
```

`./gradlew test` shows `PASSED`, `SKIPPED` or `FAILED` for each test.

## Database

Tests always use SQLite, also when the plugin is set to MySQL, MariaDB or PostgreSQL. Queries that depend on the database have to be checked on a real server.

## Limits

MockBukkit is not a real server. When your code calls something it has not implemented, the test is reported as **skipped**, not failed. Check the log, and try that part on a real server.
