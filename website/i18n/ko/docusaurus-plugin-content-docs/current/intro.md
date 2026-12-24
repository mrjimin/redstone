---
sidebar_position: 1
title: 소개
---

# 소개

Redstone은 Spring Boot의 개발 방식을 Paper 플러그인에 가져와요. 클래스를 선언하면 프레임워크가 만들고 연결해요.

```kotlin
@RedstoneApplication
class MyPlugin : RedstonePlugin()
```

메인 클래스는 이게 전부예요. 나머지는 패키지 스캔으로 찾는 컴포넌트예요.

## Spring을 써봤다면

| Spring | Redstone |
|---|---|
| `@SpringBootApplication` | `@RedstoneApplication` |
| `ApplicationContext` | `RedstoneContext` |
| `@Component` `@Service` `@Repository` | 이름이 같아요 |
| `@Configuration` + `@Bean` | 이름이 같아요 |
| `@ConfigurationProperties` | 이름이 같아요 |
| `@PostConstruct` `@PreDestroy` | 이름이 같아요 |
| `@RestController` + `@RequestMapping` | `@CommandController` + `@CommandMapping` |
| `@Scheduled` | `@Scheduled` (코루틴) |

:::note
Redstone은 Spring에서 영감을 받았지만 Spring이 아니며, 모든 기능을 지원하지는 않아요.
:::
