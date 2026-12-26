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

## 도움말 설명 번역 {#help}

`description`에 언어 파일의 키를 쓰면 플레이어마다 자기 언어로 보여요. 키가 아니면 적은 글자가 그대로 나와요.

```kotlin
@Execute("set", "설정", description = "home.help.set")
```

```yaml title="lang/ko_kr.yml"
home:
  help:
    set: "집을 저장해요"
```

`@Command`의 `description`도 키를 쓸 수 있고, `/help`에는 기본 언어로 등록돼요.

## 리로드 명령어 {#reload}

```kotlin
@Command("shop")
@ReloadCommand("reload", "리로드")
class ShopCommand {
    @Execute
    fun open(player: Player) { }
}
```

`/shop reload`와 `/shop 리로드`가 생겨요. 함수를 따로 쓰지 않아도 `application.yml`과 언어 파일을 다시 읽고 결과를 알려 줘요. 오류가 있으면 콘솔에 남겨요.

| 값 | 기본값 |
|---|---|
| 이름 | `reload` |
| `permission` | `<플러그인 이름>.reload` (OP만) |

## 메시지

예외를 던지면 보낸 사람에게 메시지가 가요.

```kotlin
throw CommandException(lang.notFound(player, name))   // 플레이어 언어로
throw CommandException("&cNo such home.")             // 글자 그대로, & 색 코드만
```

`lang.notFound`는 `Component`를 돌려주는 `@Lang` 함수예요. 글자로 넘기면 MiniMessage 태그는 해석하지 않아서 플레이어가 입력한 값을 넣어도 안전해요.

기본 문구는 한국어와 영어로 들어 있어요. 바꾸려면 언어 파일에 같은 키를 적어요.

`application.yml`이 아니라 언어 파일에 적어요. 모두에게 적용하려면 프로젝트의 `src/main/resources/lang/`에, 한 서버만 바꾸려면 서버의 `plugins/<플러그인>/lang/`에 적어요. 파일이 없으면 만들면 돼요.

```yaml title="lang/en_us.yml"
redstone:
  command:
    no-permission: "&cNope."
```

| 키 (`redstone.command.` 뒤) | 언제 | 한국어 기본 문구 | 영어 기본 문구 |
|---|---|---|---|
| `no-permission` | 권한이 없을 때 | 권한이 없어요. | You don't have permission. |
| `players-only` | 플레이어 전용 명령어를 콘솔 등에서 썼을 때 | 플레이어만 사용할 수 있어요. | Only players can use this command. |
| `console-only` | 콘솔 전용 명령어를 다른 대상이 썼을 때 | 콘솔에서만 사용할 수 있어요. | Only the console can use this command. |
| `unsupported-sender` | 이 대상은 쓸 수 없는 명령어일 때 | 이 대상은 사용할 수 없어요. | You can't use this command. |
| `cooldown` | `@Cooldown`이 끝나지 않았을 때 | `{seconds}`초 뒤에 다시 사용할 수 있어요. | Try again in `{seconds}` seconds. |
| `invalid-argument` | 인자 값을 읽을 수 없을 때 | 잘못된 값: `{input}` | Invalid value: `{input}` |
| `out-of-range` | `@Range`를 벗어났을 때 | `{name}` 값은 `{min}`~`{max}` 사이여야 해요. | `{name}` must be between `{min}` and `{max}`. |
| `usage` | 인자가 모자라거나 많을 때, 도움말 | 사용법: `{usage}` | Usage: `{usage}` |
| `reloaded` | `@ReloadCommand` 성공 | 설정을 다시 불러왔어요. | Reloaded. |
| `reload-failed` | `@ReloadCommand` 실패 | 다시 불러오지 못했어요. 콘솔을 확인해 주세요. | Could not reload. Check the console. |

`{ }`는 값이 들어가는 자리예요. 색 코드는 표에서 뺐어요.

## suspend 명령어

`suspend` 명령어는 메인 스레드에서 시작하므로 `withContext` 밖에서는 Bukkit API를 써도 안전해요.

```kotlin
@Execute("stats")
suspend fun stats(player: Player) {
    val stats = withContext(Dispatchers.IO) { repository.load(player.uniqueId) }
    player.sendMessage(stats.toString())
}
```

## 확인과 추가 타입

```kotlin
@Execute("reset")
@Confirm(seconds = 10)
fun reset(player: Player) { }

@Execute("ban")
fun ban(sender: CommandSender, target: OfflinePlayer, duration: Duration) { }
```

`@Confirm`은 명령어를 두 번 입력해야 실행해요. `OfflinePlayer`, `Material`, `Enchantment`, `java.time.Duration`(`1d2h30m`, `90s`, `1시간30분`), `RedstoneItem`도 쓸 수 있어요.
