---
sidebar_position: 6
title: Messages
---

# Messages

Texts live in `lang/<locale>.yml`. MiniMessage and `&a` codes work, `{name}` is replaced by a value, and each player reads the language of their game.

```yaml title="src/main/resources/lang/en_us.yml"
attendance:
  done: "&aChecked in. {count} days in total, %player_name%!"
  already: "&eYou already checked in today. ({count} days)"
  title: "<gold>Attendance"
```

```yaml title="src/main/resources/lang/ko_kr.yml"
attendance:
  done: "&a출석했어요. 누적 {count}일이에요, %player_name%님!"
  already: "&e오늘은 이미 출석했어요. (누적 {count}일)"
  title: "<gold>출석체크"
```

The files are copied to the plugin folder on the first start. A key missing there is read from the jar. You can add more languages such as `ja_jp.yml` on the server.

## `@Lang` interfaces

Declare the texts once and inject the interface. The function name is the key and parameter names are the placeholders.

```kotlin
@Lang("attendance")
interface AttendanceLang {
    fun done(to: Player, count: Int)
    fun already(to: Player, count: Int)
    fun title(viewer: Player): Component
}
```

```kotlin
@Command("attendance")
class AttendanceCommand(private val lang: AttendanceLang) {
    @Execute
    fun check(player: Player) = lang.done(player, 3)
}
```

| Function | Does |
|---|---|
| first parameter `Player` or `CommandSender`, no return value | sends the text to it |
| returns `Component` | gives the text; the first parameter, if it is a sender, chooses the language |

A key that is missing from the default language is reported when the plugin starts.

## Several lines {#lines}

Receive a YAML list as `List<Component>`, for example for the lore of an item. The lines are not italic, unlike plain lore.

```yaml title="lang/en_us.yml"
attendance:
  lore:
    - "&7Days: &f{count}"
    - "&eClick to check in"
```

```kotlin
@Lang("attendance")
interface AttendanceLang {
    fun lore(viewer: Player, count: Int): List<Component>
}
```

```kotlin
item.lore(lang.lore(player, 3))
```

## Choosing the language

```kotlin title="build.gradle.kts"
redstone {
    language = "ko_kr"       // default: en_us
    useClientLocale = true
}
```

A server changes them in `application.yml`.

```yaml title="application.yml"
redstone:
  lang:
    default: ko_kr           # console, and the last fallback
    use-client-locale: true  # false: everyone sees the default
```

A player reads the first text found in this order:

1. the language of their game client
2. English (`en_us`)
3. the `default` language

In a plugin without an English file, a player of another language reads the `default` one. Add `lang/en_us.yml` to show them English.

## Missing translations {#missing}

When one language file has a key that another lacks, the server says so on start and on reload.

```
lang/en_us.yml is missing: attendance.lore, attendance.title
```

## PlaceholderAPI

When [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) is installed, `%...%` placeholders work in every message without any setting. Values you pass in are never read as placeholders or tags, so text typed by players is safe.

## Keys known only at runtime

Inject `Messages`:

```kotlin
messages.send(player, "attendance.done", "count" to 3)
```

`messages.reload()` reads the files again.

## Choosing and splitting languages

```kotlin
messages.setLocale(player, "ko_kr")   // saved; null follows the game again
messages.broadcast("event.start", "name" to "PvP")
```

`messages.locales` lists the languages. A language can be split into files: `lang/ko_kr/shop.yml` adds to `lang/ko_kr.yml`.
