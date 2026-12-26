---
sidebar_position: 3
title: Configuration
---

# Configuration

Redstone settings (`redstone.*`) live in `application.yml`, and the settings of your plugin in `config.yml`. Profiles listed in `redstone.profiles.active` load `config-{profile}.yml` and `application-{profile}.yml` on top.

The file is created in the plugin folder on the first start and never overwritten. If the plugin has none, it lists the values of `redstone { }` in comments. A setting left commented follows the build.

```yaml title="config.yml"
redstone:
  profiles:
    active: dev
shop:
  tax: 0.1
  max-items: 20
```

## @Value

Inject a single property. Text after `:` is the default.

```kotlin
@Service
class ShopService(@Value("shop.tax:0.1") private val tax: Double)
```

## @ConfigurationProperties

```kotlin
@ConfigurationProperties(prefix = "shop")
data class ShopProperties(val tax: Double = 0.1, val maxItems: Int = 20)
```

## Reload {#reload}

For a command alone, [`@ReloadCommand`](../paper/commands.md#reload) is enough.

Inject `Reloader` to read the files again without a restart, for example from a command.

```kotlin
@ConfigurationProperties(prefix = "shop")
data class ShopProperties(var tax: Double = 0.1, val maxItems: Int = 20)

@Command("shop")
class ShopCommand(private val reloader: Reloader) {
    @Execute("reload")
    @Permission("shop.reload")
    fun reload(sender: CommandSender) {
        reloader.reload()
        sender.sendMessage("Reloaded")
    }
}
```

| What | After `reload()` |
|---|---|
| `var` property of `@ConfigurationProperties` | new value (`tax` above) |
| `val` property, Java record | value from startup (`maxItems` above) |
| `@Value` parameter | value from startup |
| `lang/*.yml` | new text |
| database settings, `@ConditionalOnProperty` | need a restart |

A bean that keeps something calculated from the settings can implement `Reloadable`:

```kotlin
@Service
class PriceTable(private val shop: ShopProperties) : Reloadable {
    override fun onReload() {
        // calculate again
    }
}
```

If a value cannot be read, `reload()` throws and every value stays as it was.

## Conditions

- `@ConditionalOnProperty("shop.enabled", havingValue = "true")`
- `@ConditionalOnMissingBean(Greeter::class)`
- `@ConditionalOnClass("com.example.Api")`
- `@PluginDepend("Vault")`

:::note
Moving from 0.2: rename `config.yml` to `application.yml`, move `database.yml` under `redstone.database`, remove `@EnableExposed`, and replace `ExposedTemplate` with a repository base class or `Transactions`.
:::
