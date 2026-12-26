---
sidebar_position: 1
title: Commands
---

# Commands

A `@Command` is registered as a Brigadier command. The first name is the label and the others are aliases.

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

## Parameters

The first parameter is the sender. Its type (`Player`, `ConsoleCommandSender`, `CommandSender`) limits who can use the command. A parameter with a default value is optional.

`String`, `Int`, `Long`, `Double`, `Float`, `Boolean`, `UUID`, `Player`, `World`, enum

Add your own type with a component:

```kotlin
@Component
class MaterialType : ArgumentType<Material> {
    override val type = Material::class
    override fun parse(input: String) = Material.matchMaterial(input)
    override fun suggest(sender: CommandSender) = listOf("stone", "redstone")
}
```

| Annotation | Effect |
|---|---|
| `@Permission` | Required permission, on the class or a function |
| `@Cooldown(seconds)` | Wait time after a successful run |
| `@Range(min, max)` | Numeric limits |
| `@Greedy` | Takes the rest of the input, last parameter only |
| `@Name` | Argument name in usage messages |
| `@Suggest` | Tab completion values or source |

## Translated help {#help}

When a `description` is a key of the language files, each player reads it in their language. Any other text is shown as written.

```kotlin
@Execute("set", "설정", description = "home.help.set")
```

```yaml title="lang/en_us.yml"
home:
  help:
    set: "Saves a home"
```

The `description` of `@Command` may be a key too. `/help` of the server shows it in the default language.

## Reload command {#reload}

```kotlin
@Command("shop")
@ReloadCommand("reload", "리로드")
class ShopCommand {
    @Execute
    fun open(player: Player) { }
}
```

`/shop reload` and `/shop 리로드` read `application.yml` and the language files again and tell the sender the result. You write no function. Errors go to the console.

| Value | Default |
|---|---|
| names | `reload` |
| `permission` | `<plugin name>.reload` (operators) |

## Messages

Send an error to the sender by throwing:

```kotlin
throw CommandException(lang.notFound(player, name))   // in the language of the player
throw CommandException("&cNo such home.")             // as written, only & color codes
```

`lang.notFound` is a `@Lang` function that returns `Component`. MiniMessage tags in a string stay as text, so it is safe to put player input in it.

Redstone has its own texts in English and Korean. Write the same key in a language file to replace one:

This goes in a language file, not in `application.yml`: in `src/main/resources/lang/` of the project for every server, or in `plugins/<plugin>/lang/` of one server. Create the file if there is none.

```yaml title="lang/en_us.yml"
redstone:
  command:
    no-permission: "&cNope."
```

| Key (after `redstone.command.`) | When | English default | Korean default |
|---|---|---|---|
| `no-permission` | the sender has no permission | You don't have permission. | 권한이 없어요. |
| `players-only` | a player command is used by something else | Only players can use this command. | 플레이어만 사용할 수 있어요. |
| `console-only` | a console command is used by something else | Only the console can use this command. | 콘솔에서만 사용할 수 있어요. |
| `unsupported-sender` | this kind of sender cannot use it | You can't use this command. | 이 대상은 사용할 수 없어요. |
| `cooldown` | `@Cooldown` has not ended | Try again in `{seconds}` seconds. | `{seconds}`초 뒤에 다시 사용할 수 있어요. |
| `invalid-argument` | an argument cannot be read | Invalid value: `{input}` | 잘못된 값: `{input}` |
| `out-of-range` | a number is outside `@Range` | `{name}` must be between `{min}` and `{max}`. | `{name}` 값은 `{min}`~`{max}` 사이여야 해요. |
| `usage` | arguments are missing or extra, and in the help | Usage: `{usage}` | 사용법: `{usage}` |
| `reloaded` | `@ReloadCommand` succeeded | Reloaded. | 설정을 다시 불러왔어요. |
| `reload-failed` | `@ReloadCommand` failed | Could not reload. Check the console. | 다시 불러오지 못했어요. 콘솔을 확인해 주세요. |

`{ }` marks a value. Color codes are left out of the table.

## Suspend commands

A `suspend` command starts on the main thread, so the Bukkit API is safe outside `withContext`.

```kotlin
@Execute("stats")
suspend fun stats(player: Player) {
    val stats = withContext(Dispatchers.IO) { repository.load(player.uniqueId) }
    player.sendMessage(stats.toString())
}
```

## Confirmation and more types

```kotlin
@Execute("reset")
@Confirm(seconds = 10)
fun reset(player: Player) { }

@Execute("ban")
fun ban(sender: CommandSender, target: OfflinePlayer, duration: Duration) { }
```

`@Confirm` runs the command when it is typed twice. Also supported: `OfflinePlayer`, `Material`, `Enchantment`, `java.time.Duration` (`1d2h30m`, `90s`) and `RedstoneItem`.
