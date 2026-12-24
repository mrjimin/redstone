---
sidebar_position: 1
title: Introduction
---

# Introduction

Redstone brings the programming model of Spring Boot to Paper plugins: you declare classes, the framework creates and connects them.

```kotlin
@RedstoneApplication
class MyPlugin : RedstonePlugin()
```

That is the whole main class. Everything else is a component found by package scanning.

## Coming from Spring

| Spring | Redstone |
|---|---|
| `@SpringBootApplication` | `@RedstoneApplication` |
| `ApplicationContext` | `RedstoneContext` |
| `@Component` `@Service` `@Repository` | same name |
| `@Configuration` + `@Bean` | same name |
| `@ConfigurationProperties` | same name |
| `@PostConstruct` `@PreDestroy` | same name |
| `@RestController` + `@RequestMapping` | `@CommandController` + `@CommandMapping` |
| `@Scheduled` | `@Scheduled` (coroutines) |

:::note
Redstone is inspired by Spring but is not Spring, and does not support every Spring feature.
:::
