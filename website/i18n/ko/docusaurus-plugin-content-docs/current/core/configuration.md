---
sidebar_position: 3
title: 설정 주입
---

# 설정 주입

YAML 구역을 data class에 채워서 다른 빈처럼 주입받아요.

```yaml title="config.yml"
home:
  max-homes: 3
  prices:
    default: 100
    vip: 50
```

```kotlin
@ConfigurationProperties(prefix = "home")
data class HomeProperties(
    val maxHomes: Int = 3,                       // max-homes
    val prices: Map<String, Int> = emptyMap(),
)

@ConfigurationProperties(file = "messages.yml")
data class Messages(val welcome: String = "Hello")
```

## 지원 타입

`String`, `Int`, `Long`, `Double`, `Float`, `Boolean`, enum, `List`, `Set`, `Map<String, T>`, data class

## 규칙

- 파일이 없으면 jar에 들어 있는 기본 파일을 데이터 폴더에 복사해요.
- 키가 없으면 Kotlin 기본값을 써요. 기본값도 없으면 시작에 실패해요.
- 타입이 틀리거나 YAML 문법이 틀려도 시작에 실패해요.
