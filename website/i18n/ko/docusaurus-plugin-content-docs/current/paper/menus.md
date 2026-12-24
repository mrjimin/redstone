---
sidebar_position: 5
title: 메뉴
---

# 메뉴

`Menu`를 상속한 빈이 상자 GUI가 돼요. 클릭과 드래그는 자동으로 막히고, 플러그인이 꺼지면 열린 메뉴가 닫혀요.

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

`open(player)`으로 열어요. 버튼 안에서 메뉴를 열거나 닫으면 다음 틱에 실행돼요. 다시 그리려면 `view.redraw()`를 부르세요.

## 여러 페이지

항목이 많으면 `PagedMenu`를 상속하세요. 마지막 줄에 이전/다음 버튼이 생겨요.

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
