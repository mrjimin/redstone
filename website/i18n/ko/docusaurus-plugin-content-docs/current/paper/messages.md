---
sidebar_position: 6
title: Messages
---

# 메시지

문구는 `lang/<언어>.yml`에 적어요. MiniMessage와 `&a` 색 코드를 쓰고, `{name}` 자리에 값이 들어가요. 플레이어마다 자기 게임의 언어로 보여요.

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

파일은 처음 켤 때 플러그인 폴더로 복사돼요. 거기에 없는 키는 jar 안의 파일에서 읽어요. 서버에 `ja_jp.yml` 같은 언어를 더 추가할 수도 있어요.

## `@Lang` 인터페이스

문구를 한 번 선언하고 주입받아요. 함수 이름이 키, 파라미터 이름이 치환자예요.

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

| 함수 | 동작 |
|---|---|
| 첫 파라미터가 `Player`나 `CommandSender`이고 반환값 없음 | 그 대상에게 보냄 |
| `Component` 반환 | 문구를 돌려줌. 첫 파라미터가 대상이면 그 언어를 사용 |

기본 언어에 없는 키는 플러그인이 켜질 때 알려 줘요.

## 여러 줄 {#lines}

YAML 목록은 `List<Component>`로 받아서 아이템 설명(lore)에 바로 써요. 설명 글씨는 원래 기울어지는데, 여기서는 기울이지 않아요.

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

## 언어 고르기

```kotlin title="build.gradle.kts"
redstone {
    language = "ko_kr"       // 기본 en_us
    useClientLocale = true
}
```

서버에서는 `application.yml`로 바꿔요.

```yaml title="application.yml"
redstone:
  lang:
    default: ko_kr           # 콘솔, 그리고 마지막 대체 언어
    use-client-locale: true  # false면 모두 default 언어
```

플레이어는 다음 순서로 글자를 봐요.

1. 게임 클라이언트 언어
2. 영어 (`en_us`)
3. `default` 언어

영어 파일이 없는 플러그인에서는 지원하지 않는 언어의 플레이어가 `default` 언어를 봐요. 다른 언어 사용자에게 영어를 보여주려면 `lang/en_us.yml`을 넣으세요.

## 빠진 번역 {#missing}

어떤 언어 파일에만 키가 빠져 있으면 서버를 켤 때와 reload할 때 알려줘요.

```
lang/en_us.yml is missing: attendance.lore, attendance.title
```

## PlaceholderAPI

[PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/)가 설치돼 있으면 설정 없이 모든 메시지에서 `%...%`를 쓸 수 있어요. 넘겨준 값은 치환자나 태그로 해석하지 않아서 플레이어가 입력한 글자도 안전해요.

## 실행 중에 정해지는 키

`Messages`를 주입받아요.

```kotlin
messages.send(player, "attendance.done", "count" to 3)
```

`messages.reload()`는 파일을 다시 읽어요.

## 언어 선택과 파일 나누기

```kotlin
messages.setLocale(player, "ko_kr")   // saved; null follows the game again
messages.broadcast("event.start", "name" to "PvP")
```

`messages.locales`는 언어 목록이에요. 한 언어를 여러 파일로 나눌 수 있어요. `lang/ko_kr/shop.yml`은 `lang/ko_kr.yml`에 더해져요.
