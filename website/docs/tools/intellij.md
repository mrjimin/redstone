---
sidebar_position: 2
title: IntelliJ plugin
---

# IntelliJ plugin

The plugin shows how your beans are connected and stops IntelliJ from reporting Redstone code as unused.

It needs IntelliJ IDEA 2025.2 or later.

## Install

1. Open **Settings → Plugins → Marketplace** in IntelliJ IDEA.
2. Search for **Redstone** and choose **Install**.
3. Restart the IDE.

The plugin is also on [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37711-redstone).

<iframe width="384px" height="319px" frameBorder="0" title="Redstone on JetBrains Marketplace" src="https://plugins.jetbrains.com/embeddable/card/37711"></iframe>

### Build from source

The first build downloads IntelliJ IDEA 2025.2 (about 1 GB).

```bash
./gradlew intellij
```

Then choose `target/redstone-intellij.zip` in **Settings → Plugins → ⚙ → Install Plugin from Disk**.
To build against an installed IDE, add `-PidePath="..."` to `./gradlew -p redstone-intellij buildPlugin`.

## Gutter icons

Choose them in **Settings → Editor → General → Gutter Icons**, under Redstone.

| Icon | Option | Default | Click goes to |
|---|---|---|---|
| ![Bean](/img/intellij/bean.svg) | Beans (classes and `@Bean`) | on | the places that receive the bean |
| ![Injected](/img/intellij/injected.svg) | Injected parameters | off | the injected bean, or the `@Suggest` source |
| ![Handler](/img/intellij/handler.svg) | Events, commands and scheduled functions | off | the event, the command class or the `@Suggest` arguments |

A bean that nothing injects, such as a command, still has its icon. There is nowhere else to go from it.

## Unused warnings

These are not reported as unused, even with every icon turned off:

- the `@RedstoneApplication` class and component classes
- `@Bean`, `@Subscribe`, `@Execute`, `@Scheduled`, `@ExceptionHandler`, `@PostConstruct` and `@PreDestroy` functions
- functions and properties named by `@Suggest(from = "...")`
