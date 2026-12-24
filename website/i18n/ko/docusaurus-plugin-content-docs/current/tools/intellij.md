---
sidebar_position: 1
title: IntelliJ 플러그인
---

# IntelliJ 플러그인

빈과 주입 지점에 거터 아이콘을 붙여 주는 플러그인이에요.

- 빈 클래스나 `@Bean` 함수: 이 빈을 주입받는 곳으로 이동
- 생성자 매개변수: 주입되는 빈으로 이동

```bash
./gradlew -p redstone-intellij buildPlugin   # redstone-intellij/build/distributions/*.zip
```

빌드한 뒤 **Settings → Plugins → ⚙ → Install Plugin from Disk**에서 zip을 선택하세요.
