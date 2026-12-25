---
sidebar_position: 1
title: 의존성 주입
---

# 의존성 주입

## 컴포넌트

애플리케이션 클래스의 패키지를 스캔해요. 다른 패키지는 `scanBasePackages`로 지정해요.

```kotlin
@RedstoneApplication(scanBasePackages = ["com.example.plugin", "com.example.shared"])
class MyPlugin : RedstonePlugin()
```

| 어노테이션 | 용도 |
|---|---|
| `@Component` | 일반 빈 |
| `@Service` | 비즈니스 로직 |
| `@Repository` | 데이터 접근 |
| `@Configuration` | `@Bean` 함수를 모은 클래스 |

## 생성자 주입

의존성은 생성자 파라미터로 받아요. 필드 주입은 없어요.

```kotlin
@Service
class RewardService(
    val repository: RewardRepository,   // 빈 하나
    val handlers: List<RewardHandler>,  // 해당 타입의 모든 빈, @Order 순
    val economy: Economy?,              // 없으면 null
    val limit: Int = 10,                // 빈이 없으면 기본값
)
```

## 후보가 여러 개일 때

```kotlin
interface Storage

@Repository @Primary
class YamlStorage : Storage

@Repository
class MemoryStorage : Storage

@Service
class Backup(@Qualifier("memoryStorage") val storage: Storage)
```

`@Qualifier` 이름, `@Primary` 빈, 파라미터 이름과 같은 빈 순서로 골라요. 빈 이름은 클래스 이름의 첫 글자를 소문자로 바꾼 것이에요.

## `@Bean`

어노테이션을 붙일 수 없는 외부 클래스에 써요.

```kotlin
@Configuration
class DatabaseConfig {
    @Bean
    fun dataSource(properties: DatabaseProperties) = HikariDataSource(properties.toHikari())
}
```

## 오류

빈이 없거나 순환 참조가 있으면 원인을 로그에 남기고 플러그인을 비활성화해요.

## 조건부 빈

`@PluginDepend`은 해당 플러그인이 켜져 있을 때만 클래스나 `@Bean` 함수를 등록해요. 먼저 로드되도록 `softdepend`에 적으세요.

```kotlin
@Component
@PluginDepend("Vault")
class VaultEconomy : Economy
```

```kotlin title="build.gradle.kts"
redstone {
    serverDependencies {
        register("Vault") { required = false }
    }
}
```

다른 조건은 `Condition`을 구현하고 `@Conditional(MyCondition::class)`로 써요.
