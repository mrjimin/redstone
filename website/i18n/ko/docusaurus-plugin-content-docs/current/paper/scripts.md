---
sidebar_position: 13
title: 스크립트
---

# 스크립트

스크립트는 플레이어에게 필요한 조건과 그다음에 일어날 일을 YAML로 적은 거예요. [items.yml](./items.md)과 [YAML 메뉴](./menus.md)가 같은 형식을 써요.

목록만 쓰면 동작이에요.

```yaml
on-right-click:
  - "message: <green>{player}님, 안녕하세요!"
  - "sound: entity.player.levelup"
```

섹션으로 쓰면 조건도 넣을 수 있어요.

```yaml
on-right-click:
  require:
    - "money: 1000"
    - "!world: nether"
  actions:
    - "take-money: 1000"
    - "give: healing_apple 3"
  deny:
    - "message: <red>돈이 부족해요"
  cooldown: 30s
```

- `require`: 모두 참이어야 해요. 앞에 `!`를 붙이면 반대가 돼요.
- `actions`: 위에서부터 실행해요.
- `deny`: 조건을 만족하지 않을 때 실행해요.
- `cooldown`: 플레이어별 대기 시간이에요(`30`, `30s`, `1d`). 서버를 다시 켜도 남아 있어요.

`take`와 `take-money`는 `require`와 함께 먼저 검사하므로, 부족하면 아무 일도 일어나지 않아요.

## 동작

| 동작 | 값 |
|---|---|
| `message`, `broadcast`, `actionbar` | 언어 키 또는 MiniMessage |
| `title` | `제목 \| 부제목` |
| `sound` | `이름 [볼륨] [높낮이]` |
| `command`, `console` | 명령어. `{player}`가 채워져요 |
| `give`, `take` | `아이템id [개수]`, Redstone 아이템 |
| `give-money`, `take-money` | 금액. [Vault](./economy.md)가 필요해요 |
| `add-stat` | `이름 [양]`, [리더보드](./leaderboards.md) 참고 |
| `open` | YAML 메뉴의 id |
| `close`, `cancel` | 값 없음. `cancel`은 아이템의 원래 동작을 막아요 |
| `delay` | `2s` 같은 시간만큼 기다린 뒤 다음 동작 |

## 조건

| 조건 | 값 |
|---|---|
| `permission`, `world` | 이름 |
| `level`, `money` | 이 값 이상 |
| `has-item` | `아이템id [개수]` |
| `stat` | `이름 [양]`, 전체 기간 |
| `compare` | `%player_health% >= 10`, `%player_gamemode% == SURVIVAL` 등 |
| `chance` | 확률(%) |

## 직접 만들기

```kotlin
@ScriptAction("heal")
class HealAction : RedstoneAction {
    override suspend fun run(context: ScriptContext, argument: String): Boolean {
        context.player.heal(argument.toDouble())
        return true // false를 돌려주면 멈추고 deny를 실행해요
    }
}

@ScriptRequirement("vip")
class VipRequirement(private val ranks: RankService) : RedstoneRequirement {
    override fun test(context: ScriptContext, argument: String) = ranks.isVip(context.player, argument)
}
```
