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

With `packet: true`, `inventory_type` can also be one of these. Only the slots are used: text fields and buttons of the window do nothing.

| `inventory_type` | Slots |
|---|---|
| `ANVIL`, `BLAST_FURNACE`, `SMOKER`, `GRINDSTONE`, `CARTOGRAPHY`, `MERCHANT` | 3 |
| `LOOM`, `SMITHING` | 4 |
| `ENCHANTING`, `STONECUTTER` | 2 |
| `BEACON` | 1 |
| `WORKBENCH` | 10 (slot 0 is the result) |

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

## Packet menus

With `redstone-nms`, a menu can exist for the client only: the server has no inventory, so nothing can be taken,
the title changes without reopening, and the 36 slots of the player can hold buttons. Set `packet: true` in YAML,
or override `packet` in a `Menu`.

```yaml
menu_title: ["<red>Shop", "<gold>Shop"]   # several titles take turns
title_interval: 10                        # ticks
update_interval: 20                       # redraws, to refresh placeholders
packet: true
size: 27
items:
  star:
    slot: 13
    material: nether_star
    interval: 5                           # ticks of each frame
    frames:
      - {material: nether_star}
      - {material: glowstone_dust}
```

Slots after `size` are the player inventory: with `size: 27`, 27 to 53 are its three rows and 54 to 62 the hotbar.
`frames`, `update_interval` and title lists work in every menu; a `Menu` in code has `refreshTicks` and `view.tick`.

## Menu events

Menus publish `MenuOpenEvent`, `MenuClickEvent` and `MenuCloseEvent` on the [event bus](#event-bus).

```kotlin
@Listener
class MenuLog {
    @Subscribe
    fun onClick(event: MenuClickEvent) { /* event.menu.id, event.slot, event.isCancelled */ }
}
```

## Event bus

Redstone events are not Bukkit events. A class that extends `RedstoneEvent` is all it takes.

```kotlin
class LevelEvent(override val player: Player, val level: Int) : RedstoneEvent(), RedstonePlayerEvent

bus.publish(LevelEvent(player, 3))                  // bus: EventBus, injected
bus.subscribe<LevelEvent> { /* or use @Subscribe */ }
```

Listeners run on the thread that publishes. Implement `RedstoneCancellable` to make an event cancellable.
