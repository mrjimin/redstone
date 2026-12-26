---
sidebar_position: 9
title: 플레이스홀더
---

# 플레이스홀더

`@Placeholder`로 PlaceholderAPI 플레이스홀더를 만들어요. 앞부분은 소문자 플러그인 이름이에요.

```kotlin
@Component
class ShopPlaceholders(private val points: PointRepository) {
    @Placeholder("points")          // %myplugin_points%
    fun points(player: Player) = points[player.uniqueId]?.amount

    @Placeholder("top")             // %myplugin_top_1%
    fun top(rank: String) = ranking(rank.toInt())
}
```

PlaceholderAPI는 선택이에요. 없으면 함수가 쓰이지 않아요. `suspend` 함수는 안 되니 DB 대신 메모리에서 읽으세요.
