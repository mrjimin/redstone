---
sidebar_position: 2
title: 생명주기
---

# 생명주기

```kotlin
@Repository
class HomeRepository {
    @PostConstruct
    fun load() { /* 주입 직후 */ }

    @PreDestroy
    fun save() { /* 플러그인이 꺼질 때 */ }
}
```

| 방법 | 실행 시점 |
|---|---|
| `@PostConstruct` | 빈이 만들어진 직후 한 번 |
| `@PreDestroy` | 종료할 때, 만든 순서의 반대로 |
| `AutoCloseable` | `close()`를 대신 불러줘요 |

생명주기 함수는 파라미터가 없어야 하고 `suspend`일 수 없어요.
