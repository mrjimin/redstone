---
sidebar_position: 13
title: Scripts
---

# Scripts

A script says in YAML what a player needs and what happens then. [items.yml](./items.md) and [YAML menus](./menus.md) use the same scripts.

A list is only actions:

```yaml
right_click_requirement:
  requirements:
    - "money: 1000"
    - "!world: world_nether"
  deny_commands:
    - "[message] <red>Not enough money"
right_click_commands:
  - "[takemoney] 1000"
  - "[give] healing_apple 3"
cooldown: 30s
```

- `…_commands`: run in order. Each line is `[name] value`.
- `…_requirement`: a list, or `requirements` and `deny_commands`. All must be true; `!` turns one around.
- `cooldown`: for each player, such as `30`, `30s` or `1d`. It is still there after a restart.

`[take]` and `[takemoney]` are checked together with the requirements, so nothing happens when the player has too little. Texts can use `%player%`, `%money%`, the [leaderboard](./leaderboards.md) values and `%<plugin>_<name>%` of [`@Placeholder`](./placeholders.md); PlaceholderAPI is only needed for those of other plugins.

## Actions

| Action | Value |
|---|---|
| `[message]`, `[broadcast]`, `[actionbar]` | a lang key or MiniMessage |
| `[title]` | `title \| subtitle` |
| `[sound]` | `name [volume] [pitch]` |
| `[player]`, `[console]` | a command; `%player%` is filled in |
| `[give]`, `[take]` | `item-id [amount]`, a Redstone item |
| `[givemoney]`, `[takemoney]` | an amount, with [Vault](./economy.md) |
| `[addstat]` | `name [amount]`, see [leaderboards](./leaderboards.md) |
| `[open]` | the id of a YAML menu |
| `[close]`, `[cancel]` | none. `[cancel]` stops what the game would do with the item |
| `[delay]` | a time such as `2s`, before the next action |

## Requirements

| Requirement | Value |
|---|---|
| `permission`, `world` | a name |
| `level`, `money` | at least this much |
| `has-item` | `item-id [amount]` |
| `stat` | `name [amount]`, of all time |
| `compare` | such as `%player_health% >= 10` or `%player_gamemode% == SURVIVAL` |
| `chance` | percent |

## Your own

```kotlin
@ScriptAction("heal")
class HealAction : RedstoneAction {
    override suspend fun run(context: ScriptContext, argument: String): Boolean {
        context.player.heal(argument.toDouble())
        return true // false stops the script and runs deny
    }
}

@ScriptRequirement("vip")
class VipRequirement(private val ranks: RankService) : RedstoneRequirement {
    override fun test(context: ScriptContext, argument: String) = ranks.isVip(context.player, argument)
}
```
