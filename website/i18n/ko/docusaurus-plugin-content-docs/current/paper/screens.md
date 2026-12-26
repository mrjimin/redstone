---
sidebar_position: 11
title: 화면 표시
---

# 화면 표시

`@Lang` 함수에 어노테이션을 붙여 글이 나올 곳을 정해요. 컴포넌트를 직접 보여주려면 `Screens`, 매초 다시 그리는 사이드바는 [`Sidebars`](sidebar.md)를 주입받으세요.

```kotlin
@Lang("shop")
interface ShopLang {
    @ActionBar fun bought(player: Player, item: String)
    @Title fun welcome(player: Player)               // two lines: title and subtitle
    @Bossbar(seconds = 10) fun event(player: Player)
}
```

```kotlin
sidebars.show(player, "&6Shop") { listOf("&7Name: &f${it.name}") }
sidebars.hide(player)
```
