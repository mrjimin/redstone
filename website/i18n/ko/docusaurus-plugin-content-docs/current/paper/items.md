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
  name: "<gold>환영 막대"
  lore:
    - "<gray>우클릭해 보세요"
  glow: true
  cooldown: 3
  on-right-click:
    - "message: <green>{player}님, 환영합니다!"
    - "sound: entity.player.levelup"
    - "cancel"
```

키: `material`, `name`, `lore`, `amount`, `glow`, `model`, `unbreakable`, `max-stack`, `enchants`, `flags`, `cooldown`, `on-right-click`, `on-left-click`, `on-shift-right-click`, `on-shift-left-click`, `on-hit`, `on-drop`. 동작: `message`, `command`, `console`, `sound`, `cancel`.

동작 직접 만들기:

```kotlin
@ItemAction("heal")
class HealAction : RedstoneItemAction {
    override fun run(use: ItemUse, argument: String) = use.player.heal(argument.toDouble())
}
```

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
