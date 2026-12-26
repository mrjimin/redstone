---
sidebar_position: 6
title: Items
---

# Items

A `RedstoneItem` has texts, looks and actions. Texts are a key of `lang/<locale>.yml` or MiniMessage, so each player sees their own language.

## A class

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

The constructor of the class takes beans like any component.

## A function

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

Put it in `src/main/resources`. `/yourplugin reload` of `@ReloadCommand` reads it again.

```yaml title="items.yml"
welcome_stick:
  material: stick
  name: "<gold>Welcome stick"
  lore:
    - "<gray>Right click"
  glow: true
  cooldown: 3
  on-right-click:
    - "message: <green>Welcome, {player}!"
    - "sound: entity.player.levelup"
    - "cancel"
```

Keys: `material`, `name`, `lore`, `amount`, `glow`, `model`, `unbreakable`, `max-stack`, `enchants`, `flags`, `cooldown` and `on-right-click`, `on-left-click`, `on-shift-right-click`, `on-shift-left-click`, `on-hit`, `on-drop`. Actions: `message`, `command`, `console`, `sound`, `cancel`.

Your own action:

```kotlin
@ItemAction("heal")
class HealAction : RedstoneItemAction {
    override fun run(use: ItemUse, argument: String) = use.player.heal(argument.toDouble())
}
```

## Items of other plugins

```kotlin
@ItemFactory("nexo")
class NexoItems : RedstoneItemFactory {
    override fun create(reference: String): ItemStack? = // ask the other plugin
}
```

Then `material: nexo:ruby` or `item("nexo:ruby")`.

## Using items

```kotlin
@Command("items")
class ItemCommand(private val items: ItemRegistry) {
    @Execute("get")
    fun get(player: Player, item: RedstoneItem) = items.give(player, item)
}
```

`items.of(stack)` returns the item of a stack, and `items.create("ruby", player)` makes one.

`items.refresh(player)` rewrites the names and lore of the items a player carries.
