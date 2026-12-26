---
sidebar_position: 6
title: 아이템
---

# 아이템

`RedstoneItem`은 글, 모양, 동작을 가진 아이템이에요. 글은 `lang/<locale>.yml`의 키나 MiniMessage라서 플레이어마다 자기 언어로 보여요.

## 클래스로 만들기

```kotlin
@Item("healing_apple")
class HealingApple : RedstoneItem(Material.APPLE) {
    init {
        name("item.apple.name")
        lore("item.apple.lore")
    }

    @OnUse(ItemTrigger.RIGHT_CLICK)
    @Cooldown(30)
    fun heal(player: Player, use: ItemUse) {
        use.cancel()
        player.heal(20.0)
    }
}
```

다른 컴포넌트처럼 생성자로 빈을 받을 수 있어요.

## 함수로 만들기

```kotlin
@Component
class Gems {
    @Item("ruby")
    fun ruby() = item(Material.EMERALD) {
        name("item.ruby.name")
        glow()
        onRightClick { use -> use.cancel() }
    }
}
```

## items.yml

`src/main/resources`에 넣어요. `@ReloadCommand`의 reload가 다시 읽어요.

```yaml title="items.yml"
welcome_stick:
  material: stick
  display_name: "<gold>환영 막대"
  lore:
    - "<gray>우클릭해 보세요"
  glow: true
  cooldown: 3
  right_click_commands:
    - "[message] <green>%player%"
    - "[sound] entity.player.levelup"
    - "[cancel]"
```

| 키 | 값 |
|---|---|
| `material` | 재료 이름 또는 `팩토리:이름` |
| `display_name`, `lore` | 언어 키 또는 MiniMessage |
| `amount`, `max_stack` | 1~99 |
| `glow`, `unbreakable` | `true` 또는 `false` |
| `model` | 리소스팩의 `item_model` |
| `enchants` | `인챈트: 레벨` |
| `flags` | `hide_enchants` 같은 아이템 플래그 |
| `components` | `/give`와 같은 데이터 컴포넌트. 예: `food={nutrition:4,saturation:2}` |
| `skull_owner` | `player_head`의 주인 |
| `<트리거>_commands` | [스크립트](./scripts.md)의 동작 |
| `<트리거>_requirement` | [스크립트](./scripts.md)의 조건 |
| `cooldown` | 트리거별 대기 시간. 예: `30s` |

트리거: `right_click`, `left_click`, `shift_right_click`, `shift_left_click`, `hit`, `drop`.

아이템의 id는 영구 데이터 `redstone:id`에 `<플러그인>:<id>`로 저장해요.

## 데이터 컴포넌트

`components`에는 게임의 모든 데이터 컴포넌트를 [마인크래프트 위키](https://minecraft.wiki/w/Data_component_format)의 이름과 필드 그대로 쓸 수 있어요.

```yaml
magic_bread:
  material: stick
  components:
    food: { nutrition: 4, saturation: 2.4, can_always_eat: true }
    consumable: { consume_seconds: 1.0 }
    rarity: epic
    "!max_damage": {}   # 재료가 원래 가진 컴포넌트를 없애요
```

`"rarity=epic"`처럼 `/give` 형식의 목록도 돼요. 이름과 설명은 `custom_name`, `lore` 컴포넌트보다 `display_name`, `lore` 키가 편해요(MiniMessage와 언어 키를 써요). 잘못 쓴 컴포넌트는 파일과 아이템 이름을 알려 주고, 그 아이템만 빠져요.

플러그인의 `items` 폴더에 파일을 더 넣을 수 있어요.

## 다른 플러그인의 아이템

```kotlin
@ItemFactory("nexo")
class NexoItems : RedstoneItemFactory {
    override fun create(reference: String): ItemStack? = // 해당 플러그인에서 가져오기
}
```

그러면 `material: nexo:ruby`나 `item("nexo:ruby")`로 써요.

## 사용하기

```kotlin
@Command("items")
class ItemCommand(private val items: ItemRegistry) {
    @Execute("get")
    fun get(player: Player, item: RedstoneItem) = items.give(player, item)
}
```

`items.of(stack)`은 아이템을 찾고, `items.create("ruby", player)`는 새로 만들어요.

`items.refresh(player)`는 플레이어가 가진 아이템의 이름과 설명을 다시 써요.

## 클라이언트 아이템

`redstone-nms`를 쓰면 서버에 저장된 것과 다른 모습을 플레이어에게 보여줄 수 있어요. `build.gradle.kts`에 추가하세요.

```kotlin
redstone {
    nms()
}
```

`client_bound`가 있는 아이템만 바뀌어요.

```yaml
ruby_sword:
  material: paper            # 서버에 저장되는 아이템
  client_bound:              # 플레이어에게 보이는 모습
    material: diamond_sword
    display_name: "<red>%player%의 루비 검"
```

`client_bound`에는 `amount`를 뺀 아이템 키를 그대로 써요. 적지 않은 것은 저장된 그대로예요.
고친 뒤 다시 불러오면 이미 가진 아이템도 새 모습이 돼요. 코드에서는 `clientBound { }`를 써요.

- 글은 패킷을 보낼 때 메인 스레드 밖에서 채워져요. 가벼운 플레이스홀더를 쓰세요.
- 클라이언트는 보이는 재료처럼 동작하니, 중요하다면 두 재료를 비슷하게 맞추세요.
- `redstone-nms`는 서버 내부 코드를 써서 마인크래프트 26.3만 지원해요.
