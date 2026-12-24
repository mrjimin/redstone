---
sidebar_position: 1
title: Commands
---

# Commands

A `@CommandController` is registered as a Brigadier command. The first name is the label and the others are aliases.

```kotlin
@CommandController("home", "집", description = "Homes")
@Permission("myplugin.home")
class HomeCommand(private val homes: HomeService) {

    @CommandMapping                       // /home
    fun list(player: Player) { }

    @CommandMapping("set", "설정")         // /home set <name>
    @Cooldown(3)
    fun set(player: Player, name: String) { }

    @CommandMapping("rename")             // /home rename <name> <newName...>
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

`String`, `Int`, `Long`, `Double`, `Boolean`, `Player`, enum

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
| `@Suggest` | Tab completion values or source |

## Messages

Send an error to the sender by throwing:

```kotlin
throw CommandException("No such home.")
```

Replace the built-in English messages:

```kotlin
@Component
class MyMessages : CommandMessages {
    override fun noPermission() = "Nope."
}
```

## Suspend commands

A `suspend` command starts on the main thread, so the Bukkit API is safe outside `withContext`.

```kotlin
@CommandMapping("stats")
suspend fun stats(player: Player) {
    val stats = withContext(Dispatchers.IO) { repository.load(player.uniqueId) }
    player.sendMessage(stats.toString())
}
```
