---
sidebar_position: 12
title: 영구 데이터
---

# 영구 데이터

플레이어, 엔티티, 블록, 아이템의 영구 데이터를 타입이 있는 키로 써요. 타입은 `String`, `Int`, `Long`, `Double`, `Float`, `Boolean`이에요.

```kotlin
val LEVEL = dataKey<Int>("myplugin:level")

player[LEVEL] = (player[LEVEL] ?: 0) + 1
stack[LEVEL] = 3
player[LEVEL] = null   // removes it
```

아이템 안에서 `data(LEVEL, 1)`을 쓰면 모든 스택에 들어가요.
