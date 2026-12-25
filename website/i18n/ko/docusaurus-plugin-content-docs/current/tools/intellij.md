---
sidebar_position: 2
title: IntelliJ 플러그인
---

# IntelliJ 플러그인

빈이 어떻게 연결되는지 보여 주고, Redstone이 호출하는 코드에 "사용되지 않습니다" 경고가 뜨지 않게 해요.

IntelliJ IDEA 2025.2 이상에서 쓸 수 있어요.

## 설치

1. IntelliJ IDEA에서 **Settings → Plugins → Marketplace**를 여세요.
2. **Redstone**을 검색하고 **Install**을 누르세요.
3. IDE를 다시 시작하세요.

[JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37711-redstone)에서도 볼 수 있어요.

<iframe width="384px" height="319px" frameBorder="0" title="Redstone on JetBrains Marketplace" src="https://plugins.jetbrains.com/embeddable/card/37711"></iframe>

### 직접 빌드하기

처음 빌드할 때 IntelliJ IDEA 2025.2를 내려받아요 (1GB 정도).

```bash
./gradlew intellij
```

**Settings → Plugins → ⚙ → Install Plugin from Disk**에서 `target/redstone-intellij.zip`을 고르세요.
설치된 IDE에 맞춰 빌드하려면 `./gradlew -p redstone-intellij buildPlugin`에 `-PidePath="..."`를 붙이세요.

## 거터 아이콘

**Settings → Editor → General → Gutter Icons**의 Redstone 항목에서 고를 수 있어요.

| 아이콘 | 설정 | 기본 | 누르면 이동하는 곳 |
|---|---|---|---|
| ![빈](/img/intellij/bean.svg) | Beans (클래스와 `@Bean`) | 켜짐 | 이 빈을 주입받는 곳 |
| ![주입](/img/intellij/injected.svg) | Injected parameters | 꺼짐 | 주입되는 빈, 또는 `@Suggest` 원본 |
| ![핸들러](/img/intellij/handler.svg) | Events, commands and scheduled functions | 꺼짐 | 이벤트, 명령어 클래스, `@Suggest` 인자 |

명령어처럼 아무 데서도 주입받지 않는 빈에도 아이콘은 떠요. 이때는 따로 이동할 곳이 없어요.

## 미사용 경고

아이콘을 모두 꺼도 아래 코드는 미사용으로 표시되지 않아요.

- `@RedstoneApplication` 클래스와 컴포넌트 클래스
- `@Bean`, `@Subscribe`, `@Execute`, `@Scheduled`, `@ExceptionHandler`, `@PostConstruct`, `@PreDestroy` 함수
- `@Suggest(from = "...")`가 이름으로 가리키는 함수와 속성
