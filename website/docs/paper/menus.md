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
        view.button(13, ItemStack(Material.APPLE)) { click ->
            shop.buy(view.player, if (click.isShiftClick) 64 else 1)
        }
    }
}
```

Call `open(player)` to show it. Opening or closing from a button runs on the next tick. Call `view.redraw()` to draw again.

## Pages

Extend `PagedMenu` for long lists. The last row holds the previous and next buttons.

```kotlin
@Component
class WarpMenu(private val warps: WarpService) : PagedMenu<Warp>("&6Warps") {
    override fun items(viewer: Player) = warps.all()
    override fun icon(item: Warp) = ItemStack(Material.ENDER_PEARL)
    override fun onSelect(view: MenuView, item: Warp, click: ClickType) {
        view.player.teleport(item.location)
    }
}
```
