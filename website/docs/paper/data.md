---
sidebar_position: 12
title: Persistent data
---

# Persistent data

Typed keys for the persistent data of players, entities, blocks and items. Types: `String`, `Int`, `Long`, `Double`, `Float`, `Boolean`.

```kotlin
val LEVEL = dataKey<Int>("myplugin:level")

player[LEVEL] = (player[LEVEL] ?: 0) + 1
stack[LEVEL] = 3
player[LEVEL] = null   // removes it
```

In an item, `data(LEVEL, 1)` adds it to every stack.
