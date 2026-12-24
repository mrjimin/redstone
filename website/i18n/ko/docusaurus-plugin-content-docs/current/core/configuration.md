---
sidebar_position: 3
title: 설정
---

# 설정

설정은 `application.yml`에 둬요. `redstone.profiles.active`에 적은 프로필은 `application-{profile}.yml`을 그 위에 덮어써요.

```yaml title="application.yml"
redstone:
  profiles:
    active: dev
shop:
  tax: 0.1
  max-items: 20
```

## @Value

값 하나를 주입해요. `:` 뒤는 기본값이에요.

```kotlin
@Service
class ShopService(@Value("shop.tax:0.1") private val tax: Double)
```

## @ConfigurationProperties

```kotlin
@ConfigurationProperties(prefix = "shop")
data class ShopProperties(val tax: Double = 0.1, val maxItems: Int = 20)
```

## 조건

- `@ConditionalOnProperty("shop.enabled", havingValue = "true")`
- `@ConditionalOnMissingBean(Greeter::class)`
- `@ConditionalOnClass("com.example.Api")`
- `@PluginDepend("Vault")`

:::note
0.2에서 옮길 때: `config.yml`을 `application.yml`로 바꾸고, `database.yml` 내용은 `redstone.database` 아래로 옮기고, `@EnableExposed`를 지우고, `ExposedTemplate`은 Repository 상속이나 `Transactions`로 바꾸세요.
:::
