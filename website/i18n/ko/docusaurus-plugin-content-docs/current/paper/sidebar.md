---
sidebar_position: 15
title: 사이드바와 탭 목록
---

# 사이드바와 탭 목록

YAML 파일로 사이드바와 Tab 목록을 그려요. `redstone { nms() }` 를 켜면 패킷으로 보내서 서버의 스코어보드를 건드리지 않아요.

| 기능 | `nms()` 없이 | `nms()` 있으면 |
| --- | --- | --- |
| 사이드바 | Bukkit 스코어보드 (Folia 불가) | 패킷 |
| 머리글, 바닥글, 앞뒤 꾸미기, 정렬 | 가능 | 가능 |
| Tab의 `nametag` 와 `number` | 불가 | 가능 |

## 사이드바

플러그인 리소스의 `sidebars/` 폴더에 사이드바마다 파일 하나를 만들어요.

```yaml
# sidebars/main.yml
priority: 0
toggle_command: sidebar
title:
  interval: 10
  frames: ["<red>Redstone", "<gold>Redstone"]
lines:
  - ""
  - "<gray>이름 <white>%player%"
  - text: "<gray>접속"
    right: "<white>%online%"
```

| 키 | 기본값 | 뜻 |
| --- | --- | --- |
| `priority` | 0 | 숫자가 큰 것부터 확인해요 |
| `auto` | true | 따로 고르지 않아도 보여요 |
| `requirement` | | 플레이어가 만족해야 하는 [조건](scripts.md) |
| `update_interval` | 20 | 플레이스홀더를 다시 읽는 간격 (틱) |
| `toggle_command` | | 사이드바를 켜고 끄는 명령어. 이름을 바꾸면 재시작해야 해요 |
| `numbers` | hidden | `shown` 이면 오른쪽 빨간 숫자를 남겨요 |
| `title` | | 글자 또는 애니메이션 |
| `lines` | | 최대 15줄. `right` 는 그 줄의 숫자 자리에 들어가요 |

플레이어는 `priority` 순서로 조건을 만족하는 첫 사이드바를 봐요.

```yaml
# sidebars/nether.yml
priority: 10
requirement:
  - "world: world_nether"
title: "<dark_red>Nether"
lines:
  - "<gray>조심하세요"
```

애니메이션은 `frames` 와 틱 단위 `interval` 로 써요. 제목, 줄, `right`, Tab 목록의 글자에 모두 쓸 수 있어요.

## 탭 목록

```yaml
# tab.yml
header:
  - "<gold>우리 서버"
footer:
  - "<gray>접속 %online%/%max_players%"
sort: true
nametag: true
number: "<yellow>%ping%"
groups:
  admin:
    requirement: ["permission: rank.admin"]
    prefix: "<red>[관리자] "
    color: red
  default:
    prefix: "<gray>"
```

플레이어는 조건을 만족하는 첫 그룹에 들어가요. `requirement` 가 없는 그룹은 누구나 들어가요. `sort` 를 켜면 먼저 적은 그룹이 목록 위에 와요. `color` 는 이름 색이고, `suffix` 는 이름 뒤에 붙어요.

`prefix`, `suffix`, `number` 의 플레이스홀더는 목록에 표시되는 플레이어 기준으로 읽어요.

:::note
`nametag` 는 클라이언트만 아는 팀에 플레이어를 넣어요. 다른 플러그인이 팀을 관리하면 꺼 두세요.
:::

## 플레이스홀더

`%player%`, `%money%` 에 더해 `%online%`, `%max_players%`, `%ping%`, `%world%` 를 PlaceholderAPI 없이 쓸 수 있어요.

## 코드에서 쓰기

```kotlin
sidebars.show(player, "&6상점") { listOf("&7이름: &f${it.name}") } // YAML 사이드바 위에 표시
sidebars.choose(player, "nether")   // 조건과 상관없이 이 사이드바
sidebars.hide(player)               // YAML 사이드바로 돌아가기
sidebars.toggle(player)             // 끄기/켜기, 저장돼요

tabs.update(player)                 // 등급이 바뀐 뒤처럼 바로 다시 그리기
tabs.group(player)                  // "admin"
```

리로드 명령어를 쓰면 둘 다 다시 읽어요.
