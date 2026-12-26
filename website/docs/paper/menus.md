---
sidebar_position: 5
title: Menus
---

# Menus

A bean that extends `Menu` is a chest GUI. Clicks and drags are cancelled for you, and open menus close when the plugin is disabled.

```kotlin
@Component
class ShopMenu(private val shop: ShopService) : Menu("&6Shop", rows = 3) {
    override fun draw(view: MenuView) {
        view.button(13, item(Material.APPLE) { name("shop.apple") }) { click ->
            shop.buy(view.player, if (click.isShiftClick) 64 else 1)
        }
    }
}
```

Call `open(player)` to show it. Opening or closing from a button runs on the next tick. Call `view.redraw()` to draw again.

Slots take [Redstone items](./items.md) only. Wrap a stack of another plugin with `stack.asRedstone()`. `view.fill(item)` fills the empty slots.

## Pages

Extend `PagedMenu` for long lists. The last row holds the previous and next buttons.

```kotlin
@Component
class WarpMenu(private val warps: WarpService) : PagedMenu<Warp>("&6Warps") {
    override fun items(viewer: Player) = warps.all()
    override fun icon(item: Warp) = item(Material.ENDER_PEARL) { name(item.name) }
    override fun onSelect(view: MenuView, item: Warp, click: ClickType) {
        view.player.teleport(item.location)
    }
}
```

## YAML menus

A file of the `menus` folder is a menu, without any code.

```yaml title="src/main/resources/menus/shop.yml"
menu_title: "<dark_gray>Shop"
open_command: shop
inventory_type: CHEST
size: 27
open_requirement:
  requirements: ["permission: example.shop"]
  deny_commands: ["[message] <red>You cannot open it"]
open_commands: ["[sound] block.chest.open"]
fill_item:
  material: gray_stained_glass_pane
  display_name: " "
items:
  buy:
    slot: 13
    material: emerald
    display_name: "<green>Buy an apple"
    lore: ["<gray>%money%"]
    cooldown: 2s
    click_requirement:
      requirements: ["money: 100"]
      deny_commands: ["[message] <red>Not enough money"]
    click_commands: ["[takemoney] 100", "[give] healing_apple"]
  top:
    type: PAGE
    source: leaderboard mined weekly
    slots: "0-8"
    material: player_head
    skull_owner: "%name%"
    display_name: "%rank%. %name%"
    lore: ["<gray>%value%"]
  next:
    type: NEXT_PAGE
    slot: 26
    material: arrow
    display_name: "%current_page%/%max_page%"
```

### Menu

| Key | Value |
|---|---|
| `menu_title` | a lang key or MiniMessage |
| `open_command` | a command or a list. A new command needs a restart |
| `inventory_type` | `CHEST`, `HOPPER`, `DISPENSER`, `DROPPER`, `FURNACE`, `BREWING`, `BARREL`, `SHULKER_BOX`, `ENDER_CHEST` |
| `size` | 9 to 54, only for `CHEST` |
| `open_requirement`, `open_commands` | a [script](./scripts.md) |
| `fill_item` | the item of the empty slots |

### Items

An item has the looks of [items.yml](./items.md), or `item: <id>` of a registered one.

| Key | Value |
|---|---|
| `type` | `ITEM` (default), `PAGE`, `NEXT_PAGE`, `PREVIOUS_PAGE` |
| `slot`, `slots` | `13` or `"0-8, 18"` |
| `priority` | of items in one slot, the lowest number is shown |
| `view_requirement` | hides the item when not met |
| `click_commands`, `left_click_commands`, `right_click_commands`, `shift_left_click_commands`, `shift_right_click_commands` | actions |
| `…_requirement`, `cooldown` | see [scripts](./scripts.md) |

### Pages

| `source` | Values |
|---|---|
| `leaderboard <stat> <period>` | `%rank%`, `%name%`, `%value%` |
| `players` | `%name%` of the online players |
| `items` | `%id%` of the registered items |
| `list` | the keys of `entries`, a list of maps |

The values work in `material`, the texts and the actions. `%current_page%` and `%max_page%` work in the title and in every item.

After a change, `/yourplugin reload` is enough. From code:

```kotlin
menus.open(player, "shop")
```
