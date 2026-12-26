---
sidebar_position: 3
title: 설정
---

# 설정

Redstone 설정(`redstone.*`)은 `application.yml`에, 내 플러그인 설정은 `config.yml`에 둬요. `redstone.profiles.active`에 적은 프로필은 `config-{profile}.yml`과 `application-{profile}.yml`을 그 위에 덮어써요.

파일은 처음 켤 때 플러그인 폴더에 만들어지고 덮어쓰지 않아요. 플러그인에 이 파일이 없으면 빌드의 `redstone { }` 값을 주석으로 적은 파일이 생겨요. 주석을 지우지 않은 설정은 빌드에 적은 값을 따라요.

```yaml title="config.yml"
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

## 다시 불러오기 {#reload}

명령어만 필요하면 [`@ReloadCommand`](../paper/commands.md#reload) 한 줄이면 돼요.

`Reloader`를 주입받으면 서버를 다시 켜지 않고 파일을 다시 읽을 수 있어요. 보통 명령어에서 써요.

```kotlin
@ConfigurationProperties(prefix = "shop")
data class ShopProperties(var tax: Double = 0.1, val maxItems: Int = 20)

@Command("shop")
class ShopCommand(private val reloader: Reloader) {
    @Execute("reload")
    @Permission("shop.reload")
    fun reload(sender: CommandSender) {
        reloader.reload()
        sender.sendMessage("다시 불러왔어요")
    }
}
```

| 대상 | `reload()` 뒤 |
|---|---|
| `@ConfigurationProperties`의 `var` 프로퍼티 | 새 값 (위의 `tax`) |
| `val` 프로퍼티, Java record | 시작할 때 값 (위의 `maxItems`) |
| `@Value` 매개변수 | 시작할 때 값 |
| `lang/*.yml` | 새 문구 |
| 데이터베이스 설정, `@ConditionalOnProperty` | 서버를 다시 켜야 해요 |

설정으로 계산한 값을 들고 있는 빈은 `Reloadable`을 구현하세요.

```kotlin
@Service
class PriceTable(private val shop: ShopProperties) : Reloadable {
    override fun onReload() {
        // 다시 계산
    }
}
```

읽을 수 없는 값이 있으면 `reload()`가 예외를 던지고 모든 값은 그대로 남아요.

## 조건

- `@ConditionalOnProperty("shop.enabled", havingValue = "true")`
- `@ConditionalOnMissingBean(Greeter::class)`
- `@ConditionalOnClass("com.example.Api")`
- `@PluginDepend("Vault")`

:::note
0.2에서 옮길 때: `config.yml`을 `application.yml`로 바꾸고, `database.yml` 내용은 `redstone.database` 아래로 옮기고, `@EnableExposed`를 지우고, `ExposedTemplate`은 Repository 상속이나 `Transactions`로 바꾸세요.
:::
