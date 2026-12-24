---
sidebar_position: 6
title: 메시지
---

# 메시지

`Messages`를 주입받으면 `messages.yml`의 문구를 보낼 수 있어요. MiniMessage와 `&a` 색 코드를 쓰고, `{name}` 자리에 값이 들어가요. 값에 든 태그는 그대로 글자로 보여요.

```yaml title="messages.yml"
home:
  added: "&a{name} added."
```

```kotlin
messages.send(player, "home.added", "name" to name)
```

`messages.reload()`로 다시 읽어요. 서버 파일에 없는 키는 jar 안의 파일에서 가져와요.
