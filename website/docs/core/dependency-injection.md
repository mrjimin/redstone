---
sidebar_position: 1
title: Dependency injection
---

# Dependency injection

## Components

Redstone scans the package of your application class. Use `scanBasePackages` to scan other packages.

```kotlin
@RedstoneApplication(scanBasePackages = ["com.example.plugin", "com.example.shared"])
class MyPlugin : RedstonePlugin()
```

| Annotation | Use for |
|---|---|
| `@Component` | Any bean |
| `@Service` | Business logic |
| `@Repository` | Data access |
| `@Configuration` | Classes declaring `@Bean` functions |

## Constructor injection

Dependencies are constructor parameters. There is no field injection.

```kotlin
@Service
class RewardService(
    val repository: RewardRepository,   // one bean
    val handlers: List<RewardHandler>,  // every bean of the type, sorted by @Order
    val economy: Economy?,              // null if there is none
    val limit: Int = 10,                // default value if there is no bean
)
```

## Choosing between candidates

```kotlin
interface Storage

@Repository @Primary
class YamlStorage : Storage

@Repository
class MemoryStorage : Storage

@Service
class Backup(@Qualifier("memoryStorage") val storage: Storage)
```

Redstone picks, in order: the `@Qualifier` name, the `@Primary` bean, then the bean named like the parameter. A bean name is the class name starting in lower case.

## `@Bean`

Use it for classes you cannot annotate.

```kotlin
@Configuration
class DatabaseConfig {
    @Bean
    fun dataSource(properties: DatabaseProperties) = HikariDataSource(properties.toHikari())
}
```

## Errors

A missing bean or a circular dependency stops the startup, logs the reason and disables the plugin.

## Conditional beans

`@PluginDepend` registers a class or `@Bean` function only when the plugins are enabled. List them in `softdepend` so they load first.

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

For other rules, implement `Condition` and use `@Conditional(MyCondition::class)`.
