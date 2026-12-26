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
title: "<dark_gray>Shop"
rows: 3
command: shop
permission: example.shop
open:
  - "sound: block.chest.open"
fill:
  material: gray_stained_glass_pane
  name: " "
items:
  buy:
    slot: 13
    item: healing_apple
    click:
      require: ["money: 100"]
      actions: ["take-money: 100", "give: healing_apple"]
      deny: ["message: <red>Not enough money"]
  secret:
    slots: "0-2"
    material: diamond
    name: "<aqua>{player}"
    lore: ["<gray>{money}"]
    show: ["permission: example.vip"]
    left-click: ["message: left"]
    right-click: ["message: right"]
```

- `item` names a registered item. Otherwise write `material`, `name`, `lore` as in [items.yml](./items.md).
- `click`, `left-click` and `right-click` are [scripts](./scripts.md). `show` hides an item when a requirement is not met.
- `command` opens the menu. A new command needs a restart; other changes need only `/yourplugin reload`.
- Texts can use `{player}`, `{money}` and the values of [leaderboards](./leaderboards.md).

From code:

```kotlin
menus.open(player, "shop")
```
