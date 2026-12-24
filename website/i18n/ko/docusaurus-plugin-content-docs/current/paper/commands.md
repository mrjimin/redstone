---
sidebar_position: 1
title: 명령어
---

# 명령어

`@Command`는 Brigadier 명령어로 등록돼요. 첫 이름이 명령어이고 나머지는 별칭이에요.

```kotlin
@Command("home", "집", description = "Homes")
@Permission("myplugin.home")
class HomeCommand(private val homes: HomeService) {

    @Execute                       // /home
    fun list(player: Player) { }

    @Execute("set", "설정", description = "Set a home")  // /home set <name>
    @Cooldown(3)
    fun set(player: Player, name: String) { }

    @Execute("rename")             // /home rename <name> <newName...>
    fun rename(
        player: Player,
        @Suggest(from = "names") name: String,
        @Greedy newName: String,
    ) { }

    private fun names(sender: CommandSender): List<String> = TODO()
}
```

## 파라미터

첫 파라미터는 보낸 사람이에요. 타입(`Player`, `ConsoleCommandSender`, `CommandSender`)에 따라 사용할 수 있는 대상이 정해져요. 기본값이 있는 파라미터는 생략할 수 있어요.

`String`, `Int`, `Long`, `Double`, `Float`, `Boolean`, `UUID`, `Player`, `World`, enum

컴포넌트를 만들면 타입을 추가할 수 있어요.

```kotlin
@Component
class MaterialType : ArgumentType<Material> {
    override val type = Material::class
    override fun parse(input: String) = Material.matchMaterial(input)
    override fun suggest(sender: CommandSender) = listOf("stone", "redstone")
}
```

| 어노테이션 | 효과 |
|---|---|
| `@Permission` | 필요한 권한 (클래스나 함수) |
| `@Cooldown(seconds)` | 성공한 뒤 기다리는 시간 |
| `@Range(min, max)` | 숫자 범위 |
| `@Greedy` | 남은 입력 전체, 마지막 파라미터만 |
| `@Name` | 사용법에 보이는 인자 이름 |
| `@Suggest` | 자동완성 값 또는 제공 대상 |

## 메시지

예외를 던지면 보낸 사람에게 메시지가 가요.

```kotlin
throw CommandException("No such home.")
```

기본 영어 메시지를 바꾸려면:

```kotlin
@Component
class MyMessages : CommandMessages {
    override fun noPermission() = "Nope."
}
```

## suspend 명령어

`suspend` 명령어는 메인 스레드에서 시작하므로 `withContext` 밖에서는 Bukkit API를 써도 안전해요.

```kotlin
@Execute("stats")
suspend fun stats(player: Player) {
    val stats = withContext(Dispatchers.IO) { repository.load(player.uniqueId) }
    player.sendMessage(stats.toString())
}
```
