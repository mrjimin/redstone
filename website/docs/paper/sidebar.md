---
sidebar_position: 15
title: Sidebar and player list
---

# Sidebar and player list

YAML files draw the sidebar and the Tab list. With `redstone { nms() }` they are sent as packets, so the scoreboard of the server is not changed.

| Feature | Without `nms()` | With `nms()` |
| --- | --- | --- |
| Sidebar | A Bukkit scoreboard, not on Folia | Packets |
| Header, footer, prefix, suffix, order | Yes | Yes |
| `nametag` and `number` of the Tab list | No | Yes |

## Sidebar

Put one file for each board in `sidebars/` in the resources of your plugin.

```yaml
# sidebars/main.yml
priority: 0
toggle_command: sidebar
title:
  interval: 10
  frames: ["<red>Redstone", "<gold>Redstone"]
lines:
  - ""
  - "<gray>Name <white>%player%"
  - text: "<gray>Online"
    right: "<white>%online%"
```

| Key | Default | Meaning |
| --- | --- | --- |
| `priority` | 0 | Boards with a higher number are checked first |
| `auto` | true | Shows without being chosen |
| `requirement` | | [Requirements](scripts.md) that the player has to meet |
| `update_interval` | 20 | Ticks between reading the placeholders again |
| `toggle_command` | | Command that turns the sidebar on and off. A new name needs a restart |
| `numbers` | hidden | `shown` keeps the red numbers at the right |
| `title` | | A text or an animation |
| `lines` | | Up to 15 lines. `right` replaces the number of a line |

A player sees the first board by `priority` whose requirements they meet.

```yaml
# sidebars/nether.yml
priority: 10
requirement:
  - "world: world_nether"
title: "<dark_red>Nether"
lines:
  - "<gray>Be careful"
```

An animation is `frames` with the `interval` in ticks. It works for the title, a line, `right`, and the texts of the Tab list.

## Player list

```yaml
# tab.yml
header:
  - "<gold>My Server"
footer:
  - "<gray>Online %online%/%max_players%"
sort: true
nametag: true
number: "<yellow>%ping%"
groups:
  admin:
    requirement: ["permission: rank.admin"]
    prefix: "<red>[Admin] "
    color: red
  default:
    prefix: "<gray>"
```

A player is in the first group whose requirements they meet, and a group without `requirement` takes everyone. With `sort`, groups written first are higher in the list. `color` is the color of the name itself. `suffix` goes after the name.

Placeholders of `prefix`, `suffix` and `number` are read for the listed player.

:::note
`nametag` puts each player in a team that only the client knows. Turn it off when another plugin manages teams.
:::

## Placeholders

Besides `%player%` and `%money%`, `%online%`, `%max_players%`, `%ping%` and `%world%` work without PlaceholderAPI.

## From code

```kotlin
sidebars.show(player, "&6Shop") { listOf("&7Name: &f${it.name}") } // over the YAML boards
sidebars.choose(player, "nether")   // this board, whatever its requirement says
sidebars.hide(player)               // back to the boards of the YAML files
sidebars.toggle(player)             // off or on, and saved

tabs.update(player)                 // draw now, such as after a rank change
tabs.group(player)                  // "admin"
```

Both are read again by the reload command.
