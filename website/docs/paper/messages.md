---
sidebar_position: 6
title: Messages
---

# Messages

Inject `Messages` to send texts of `messages.yml`. MiniMessage and `&a` codes work, and `{name}` is replaced. Tags inside values are shown as text.

```yaml title="messages.yml"
home:
  added: "&a{name} added."
```

```kotlin
messages.send(player, "home.added", "name" to name)
```

`messages.reload()` reads it again. Keys missing on the server come from the file inside the jar.
