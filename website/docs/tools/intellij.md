---
sidebar_position: 1
title: IntelliJ plugin
---

# IntelliJ plugin

The plugin adds gutter icons to beans and injection points.

- On a bean class or `@Bean` function: go to the places that receive it.
- On a constructor parameter: go to the bean that is injected.

```bash
./gradlew -p redstone-intellij buildPlugin   # redstone-intellij/build/distributions/*.zip
```

Build it, then install the zip with **Settings → Plugins → ⚙ → Install Plugin from Disk**.
