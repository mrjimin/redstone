---
sidebar_position: 2
title: Lifecycle
---

# Lifecycle

```kotlin
@Repository
class HomeRepository {
    @PostConstruct
    fun load() { /* right after injection */ }

    @PreDestroy
    fun save() { /* when the plugin is disabled */ }
}
```

| Mechanism | When it runs |
|---|---|
| `@PostConstruct` | Once, right after the bean is created |
| `@PreDestroy` | On disable, in reverse creation order |
| `AutoCloseable` | `close()` is called for you |

Lifecycle functions take no parameters and cannot be `suspend`.
