---
sidebar_position: 13
title: Scripts
---

# Scripts

A script says in YAML what a player needs and what happens then. [items.yml](./items.md) and [YAML menus](./menus.md) use the same scripts.

A list is only actions:

```yaml
on-right-click:
  - "message: <green>Hello, {player}!"
  - "sound: entity.player.levelup"
```

A section also has requirements:

```yaml
on-right-click:
  require:
    - "money: 1000"
    - "!world: nether"
  actions:
    - "take-money: 1000"
    - "give: healing_apple 3"
  deny:
    - "message: <red>Not enough money"
  cooldown: 30s
```

- `require`: all of them must be true. `!` turns one around.
- `actions`: run in order.
- `deny`: runs when a requirement is not met.
- `cooldown`: for each player, such as `30`, `30s` or `1d`. It is still there after a restart.

`take` and `take-money` are checked together with `require`, so nothing happens when the player has too little.

## Actions

| Action | Value |
|---|---|
| `message`, `broadcast`, `actionbar` | a lang key or MiniMessage |
| `title` | `title \| subtitle` |
| `sound` | `name [volume] [pitch]` |
| `command`, `console` | a command; `{player}` is filled in |
| `give`, `take` | `item-id [amount]`, a Redstone item |
| `give-money`, `take-money` | an amount, with [Vault](./economy.md) |
| `add-stat` | `name [amount]`, see [leaderboards](./leaderboards.md) |
| `open` | the id of a YAML menu |
| `close`, `cancel` | none. `cancel` stops what the game would do with the item |
| `delay` | a time such as `2s`, before the next action |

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
