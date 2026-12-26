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
menu_title: "<dark_gray>상점"
open_command: shop
inventory_type: CHEST
size: 27
open_requirement:
  requirements: ["permission: example.shop"]
  deny_commands: ["[message] <red>열 수 없어요"]
open_commands: ["[sound] block.chest.open"]
fill_item:
  material: gray_stained_glass_pane
  display_name: " "
items:
  buy:
    slot: 13
    material: emerald
    display_name: "<green>사과 사기"
    lore: ["<gray>%money%"]
    cooldown: 2s
    click_requirement:
      requirements: ["money: 100"]
      deny_commands: ["[message] <red>돈이 부족해요"]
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

### 메뉴

| 키 | 값 |
|---|---|
| `menu_title` | 언어 키 또는 MiniMessage |
| `open_command` | 명령어 하나 또는 목록. 새 명령어는 재시작이 필요해요 |
| `inventory_type` | `CHEST`, `HOPPER`, `DISPENSER`, `DROPPER`, `FURNACE`, `BREWING`, `BARREL`, `SHULKER_BOX`, `ENDER_CHEST` |
| `size` | 9~54, `CHEST`에서만 |
| `open_requirement`, `open_commands` | [스크립트](./scripts.md) |
| `fill_item` | 빈칸을 채우는 아이템 |

`packet: true`면 `inventory_type`에 아래 타입도 쓸 수 있어요. 칸만 사용하고, 창의 입력칸과 버튼은 동작하지 않아요.

| `inventory_type` | 칸 수 |
|---|---|
| `ANVIL`, `BLAST_FURNACE`, `SMOKER`, `GRINDSTONE`, `CARTOGRAPHY`, `MERCHANT` | 3 |
| `LOOM`, `SMITHING` | 4 |
| `ENCHANTING`, `STONECUTTER` | 2 |
| `BEACON` | 1 |
| `WORKBENCH` | 10 (0번이 결과 칸) |

### 아이템

[items.yml](./items.md)의 모양 키를 쓰거나, `item: <id>`로 등록된 아이템을 써요.

| 키 | 값 |
|---|---|
| `type` | `ITEM`(기본), `PAGE`, `NEXT_PAGE`, `PREVIOUS_PAGE` |
| `slot`, `slots` | `13` 또는 `"0-8, 18"` |
| `priority` | 같은 칸에 여러 개면 숫자가 낮은 것을 보여줘요 |
| `view_requirement` | 만족하지 않으면 숨겨요 |
| `click_commands`, `left_click_commands`, `right_click_commands`, `shift_left_click_commands`, `shift_right_click_commands` | 동작 |
| `…_requirement`, `cooldown` | [스크립트](./scripts.md) 참고 |

### 페이지

| `source` | 값 |
|---|---|
| `leaderboard <통계> <기간>` | `%rank%`, `%name%`, `%value%` |
| `players` | 접속 중인 플레이어의 `%name%` |
| `items` | 등록된 아이템의 `%id%` |
| `list` | `entries`(맵 목록)의 키 |

값은 `material`, 글, 동작에서 쓸 수 있어요. `%current_page%`와 `%max_page%`는 제목과 모든 아이템에서 돼요.

바꾼 뒤에는 `/플러그인이름 reload`면 충분해요. 코드에서 열기:

```kotlin
menus.open(player, "shop")
```

## 패킷 메뉴

`redstone-nms`를 쓰면 클라이언트에만 있는 메뉴를 만들 수 있어요. 서버에 인벤토리가 없어서 아이템을 꺼낼 수 없고,
다시 열지 않고 제목이 바뀌며, 플레이어 인벤토리 36칸에도 버튼을 둘 수 있어요. YAML에서는 `packet: true`,
`Menu` 코드에서는 `packet`을 재정의해요.

```yaml
menu_title: ["<red>상점", "<gold>상점"]    # 여러 개면 차례로 바뀌어요
title_interval: 10                        # 틱
update_interval: 20                       # 다시 그려서 플레이스홀더를 갱신
packet: true
size: 27
items:
  star:
    slot: 13
    material: nether_star
    interval: 5                           # 프레임마다의 틱
    frames:
      - {material: nether_star}
      - {material: glowstone_dust}
```

`size` 뒤의 칸은 플레이어 인벤토리예요. `size: 27`이면 27~53은 위 3줄, 54~62는 핫바예요.
`frames`, `update_interval`, 제목 목록은 모든 메뉴에서 되고, 코드 메뉴에는 `refreshTicks`와 `view.tick`이 있어요.

## 메뉴 이벤트

메뉴는 [이벤트 버스](#이벤트-버스)에 `MenuOpenEvent`, `MenuClickEvent`, `MenuCloseEvent`를 보내요.

```kotlin
@Listener
class MenuLog {
    @Subscribe
    fun onClick(event: MenuClickEvent) { /* event.menu.id, event.slot, event.isCancelled */ }
}
```

## 이벤트 버스

Redstone 이벤트는 Bukkit 이벤트가 아니에요. `RedstoneEvent`를 상속한 클래스면 충분해요.

```kotlin
class LevelEvent(override val player: Player, val level: Int) : RedstoneEvent(), RedstonePlayerEvent

bus.publish(LevelEvent(player, 3))                  // bus: 주입받은 EventBus
bus.subscribe<LevelEvent> { /* 또는 @Subscribe */ }
```

리스너는 이벤트를 보낸 스레드에서 실행돼요. 취소할 수 있게 하려면 `RedstoneCancellable`을 구현하세요.
