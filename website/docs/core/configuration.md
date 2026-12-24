---
sidebar_position: 3
title: Configuration
---

# Configuration

Settings live in `application.yml`. Profiles listed in `redstone.profiles.active` load `application-{profile}.yml` on top of it.

```yaml title="application.yml"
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

## Conditions

- `@ConditionalOnProperty("shop.enabled", havingValue = "true")`
- `@ConditionalOnMissingBean(Greeter::class)`
- `@ConditionalOnClass("com.example.Api")`
- `@PluginDepend("Vault")`

:::note
Moving from 0.2: rename `config.yml` to `application.yml`, move `database.yml` under `redstone.database`, remove `@EnableExposed`, and replace `ExposedTemplate` with a repository base class or `Transactions`.
:::
