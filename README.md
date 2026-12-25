<p align="center">
  <a href="https://mrjimin.github.io/redstone/"><img src="assets/banner.png" alt="Redstone" width="100%"></a>
</p>

<p align="center">
  <a href="https://github.com/mrjimin/redstone/actions/workflows/build.yml"><img src="https://github.com/mrjimin/redstone/actions/workflows/build.yml/badge.svg" alt="build"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge" alt="Kotlin 2.4">
  <img src="https://img.shields.io/badge/Java-25-f89820?style=for-the-badge" alt="Java 25">
  <img src="https://img.shields.io/badge/Paper-26.3-ff3b2f?style=for-the-badge" alt="Paper 26.3">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache--2.0-6db33f?style=for-the-badge" alt="License Apache-2.0"></a>
  <a href="https://plugins.gradle.org/plugin/io.github.mrjimin.redstone"><img src="https://img.shields.io/gradle-plugin-portal/v/io.github.mrjimin.redstone?style=for-the-badge&label=Gradle%20Plugin" alt="Gradle plugin"></a>
  <a href="https://plugins.jetbrains.com/plugin/37711-redstone"><img src="https://img.shields.io/jetbrains/plugin/v/37711?style=for-the-badge&label=IntelliJ%20Plugin" alt="IntelliJ plugin"></a>
</p>

<p align="center">
  <a href="https://mrjimin.github.io/redstone/">Documentation</a> ·
  <a href="#quick-start">Quick start</a> ·
  <a href="redstone-example">Example</a> ·
  <a href="CHANGELOG.md">Changelog</a>
</p>

<p align="center"><a href="README.md">English</a> · <a href="README.ko.md">한국어</a></p>

---

**Redstone** is a Spring-style framework for Paper plugins. Write classes, add annotations, and let the framework create, connect and register them.

## Features

| Feature | Annotations |
|---|---|
| Dependency injection | `@Component` `@Service` `@Repository` `@Bean` |
| Lifecycle | `@PostConstruct` `@PreDestroy` |
| Typed configuration | `application.yml` `@Value` `@ConfigurationProperties` |
| Auto-configuration | Add the dependency |
| Java support | [Docs](https://mrjimin.github.io/redstone/docs/java) |
| Events | `@Listener` `@Subscribe` |
| Chest menus | `Menu` `PagedMenu` |
| Languages and error handling | `@Lang` `@ExceptionHandler` |
| Commands with tab completion | `@Command` `@Execute` |
| Coroutine scheduler | `@Scheduled` |
| Conditional beans | `@PluginDepend` `@Conditional` |
| Database and player data (optional module) | `DatabaseRepository` `PlayerRepository` `PlayerTable` `@Table` |

## Quick start

```kotlin
plugins {
    id("io.github.mrjimin.redstone") version "1.0.0"
}
```

That is the whole build file. `paper-plugin.yml` is generated. See **[Getting started](https://mrjimin.github.io/redstone/docs/getting-started)**.

```kotlin
@RedstoneApplication
class MyPlugin : RedstonePlugin()

@ConfigurationProperties(prefix = "greeting")
data class GreetingProperties(val message: String = "Hello")

@Service
class GreetingService(private val properties: GreetingProperties) {
    fun greet(name: String) = "${properties.message}, $name!"
}

@Command("greet")
class GreetCommand(private val greetings: GreetingService) {
    @Execute
    fun greet(sender: CommandSender) = sender.sendMessage(greetings.greet(sender.name))
}
```

<details>
<summary><b>Startup log</b></summary>

```text
 ____          _     _
|  _ \ ___  __| |___| |_ ___  _ __   ___
| |_) / _ \/ _` / __| __/ _ \| '_ \ / _ \
|  _ <  __/ (_| \__ \ || (_) | | | |  __/
|_| \_\___|\__,_|___/\__\___/|_| |_|\___|
 :: Redstone ::
Started MyPlugin in 42 ms (4 beans)
```

</details>

## Modules

| Module | Role |
|---|---|
| [`redstone-core`](redstone-core) | Container, scanning, configuration binding |
| [`redstone-paper`](redstone-paper) | Plugin base class, commands, listeners, scheduler |
| [`redstone-database`](redstone-database) | Exposed database support (optional) |
| [`redstone-test`](redstone-test) | Tests on a mock server (optional) |
| [`redstone-gradle`](redstone-gradle) | Gradle plugin: build setup and `paper-plugin.yml` |
| [`redstone-example`](redstone-example) | Example plugin |

## IntelliJ plugin

Gutter icons for beans and no false unused warnings. Install **[Redstone](https://plugins.jetbrains.com/plugin/37711-redstone)** from **Settings → Plugins → Marketplace**. See the [plugin guide](https://mrjimin.github.io/redstone/docs/tools/intellij).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Releases are described in [PUBLISHING.md](PUBLISHING.md).

## License

[Apache License 2.0](LICENSE)

---

<p align="center"><sub>Not affiliated with Mojang, Microsoft, PaperMC or Spring.</sub></p>
