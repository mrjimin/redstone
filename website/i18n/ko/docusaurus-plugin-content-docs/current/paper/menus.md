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
        view.button(13, item(Material.APPLE) { name("shop.apple") }) { click ->
            shop.buy(view.player, if (click.isShiftClick) 64 else 1)
        }
    }
}
```

`open(player)`으로 열어요. 버튼 안에서 메뉴를 열거나 닫으면 다음 틱에 실행돼요. 다시 그리려면 `view.redraw()`를 부르세요.

메뉴 칸에는 [Redstone 아이템](./items.md)만 넣을 수 있어요. 다른 플러그인의 `ItemStack`은 `stack.asRedstone()`으로 감싸세요. `view.fill(item)`은 빈 칸을 채워요.

## 여러 페이지

항목이 많으면 `PagedMenu`를 상속하세요. 마지막 줄에 이전/다음 버튼이 생겨요.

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

## YAML 메뉴

`menus` 폴더의 파일 하나가 메뉴 하나예요. 코드는 필요 없어요.

```yaml title="src/main/resources/menus/shop.yml"
title: "<dark_gray>상점"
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
      deny: ["message: <red>돈이 부족해요"]
  secret:
    slots: "0-2"
    material: diamond
    name: "<aqua>{player}"
    lore: ["<gray>{money}"]
    show: ["permission: example.vip"]
    left-click: ["message: left"]
    right-click: ["message: right"]
```

- `item`은 등록된 아이템의 id예요. 그렇지 않으면 [items.yml](./items.md)처럼 `material`, `name`, `lore`를 써요.
- `click`, `left-click`, `right-click`은 [스크립트](./scripts.md)예요. `show`의 조건을 만족하지 않으면 아이템을 숨겨요.
- `command`는 메뉴를 여는 명령어예요. 새 명령어는 재시작이 필요하고, 나머지 변경은 `/플러그인이름 reload`로 반영돼요.
- 글에는 `{player}`, `{money}`, [리더보드](./leaderboards.md) 값을 쓸 수 있어요.

코드에서 열기:

```kotlin
menus.open(player, "shop")
```
