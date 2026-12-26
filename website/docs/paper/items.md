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
  display_name: "<gold>Welcome stick"
  lore:
    - "<gray>Right click"
  glow: true
  cooldown: 3
  right_click_commands:
    - "[message] <green>%player%"
    - "[sound] entity.player.levelup"
    - "[cancel]"
```

| Key | Value |
|---|---|
| `material` | a material, or `factory:reference` |
| `display_name`, `lore` | a lang key or MiniMessage |
| `amount`, `max_stack` | 1 to 99 |
| `glow`, `unbreakable` | `true` or `false` |
| `model` | the `item_model` of a resource pack |
| `enchants` | `enchantment: level` |
| `flags` | item flags such as `hide_enchants` |
| `components` | data components as in `/give`, such as `food={nutrition:4,saturation:2}` |
| `skull_owner` | the player of a `player_head` |
| `<trigger>_commands` | actions of a [script](./scripts.md) |
| `<trigger>_requirement` | requirements of a [script](./scripts.md) |
| `cooldown` | for each trigger, such as `30s` |

Triggers: `right_click`, `left_click`, `shift_right_click`, `shift_left_click`, `hit`, `drop`.

The id of an item is kept in the persistent data `redstone:id`, as `<plugin>:<id>`.

## Data components

`components` takes every data component of the game, with the names and fields of the [Minecraft Wiki](https://minecraft.wiki/w/Data_component_format).

```yaml
magic_bread:
  material: stick
  components:
    food: { nutrition: 4, saturation: 2.4, can_always_eat: true }
    consumable: { consume_seconds: 1.0 }
    rarity: epic
    "!max_damage": {}   # removes a component of the material
```

A list of `/give` lines such as `"rarity=epic"` works too. `display_name` and `lore` are easier than `custom_name` and `lore` components, because they take MiniMessage and lang keys. A wrong component is reported with the file and the item, and only that item is left out.

More files can go in the `items` folder of the plugin.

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

## Client items

With `redstone-nms`, an item can look different to players than what the server stores. Add it in `build.gradle.kts`:

```kotlin
redstone {
    nms()
}
```

Only items with a `client_bound` section change:

```yaml
ruby_sword:
  material: paper            # what the server stores
  client_bound:              # what players see
    material: diamond_sword
    display_name: "<red>%player%'s ruby sword"
```

`client_bound` takes the same keys as the item, without `amount`. What it leaves out stays as stored.
Change it, run your reload command, and items players already have look new. In code, use `clientBound { }`.

- The texts are filled when a packet is sent, outside the main thread. Use light placeholders.
- The client behaves as with the material it sees, so keep both close when that matters.
- `redstone-nms` uses server internals and only supports Minecraft 26.3.
