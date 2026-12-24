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
</p>

<p align="center">
  <a href="https://mrjimin.github.io/redstone/">📖 Documentation</a> ·
  <a href="#-quick-start">🚀 Quick start</a> ·
  <a href="redstone-example">🧩 Example</a> ·
  <a href="CHANGELOG.md">📝 Changelog</a>
</p>

<p align="center"><b>English</b> · <a href="README.ko.md">한국어</a></p>

---

**Redstone** is a Spring-style framework for Paper plugins. Write classes, add annotations, and let the framework create, connect and register them.

## ✨ Features

| | Feature | Annotations |
|---|---|---|
| 🔌 | Dependency injection | `@Component` `@Service` `@Repository` `@Bean` |
| ♻️ | Lifecycle | `@PostConstruct` `@PreDestroy` |
| ⚙️ | Typed configuration | `@ConfigurationProperties` |
| ⌨️ | Commands with tab completion | `@CommandController` `@CommandMapping` |
| ⏱️ | Coroutine scheduler | `@Scheduled` |
| 🔀 | Conditional beans | `@ConditionalOnPlugin` `@Conditional` |

## 🚀 Quick start

> [!NOTE]
> Redstone is not on Maven Central yet. Publish it locally first:
>
> ```bash
> ./gradlew publishToMavenLocal
> ```

```kotlin
dependencies {
    implementation("io.github.mrjimin:redstone-paper:0.1.0")
}
```

Then finish the setup with **[Getting started](https://mrjimin.github.io/redstone/docs/getting-started)**.

```kotlin
@RedstoneApplication
class MyPlugin : RedstonePlugin()

@ConfigurationProperties(prefix = "greeting")
data class GreetingProperties(val message: String = "Hello")

@Service
class GreetingService(private val properties: GreetingProperties) {
    fun greet(name: String) = "${properties.message}, $name!"
}

@CommandController("greet")
class GreetCommand(private val greetings: GreetingService) {
    @CommandMapping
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

## 📦 Modules

| Module | Role |
|---|---|
| [`redstone-core`](redstone-core) | Container, scanning, configuration binding |
| [`redstone-paper`](redstone-paper) | Plugin base class, commands, listeners, scheduler |
| [`redstone-example`](redstone-example) | Example plugin |

## 📚 Documentation

<p align="center">
  <a href="https://mrjimin.github.io/redstone/"><img src="assets/docs-card.png" alt="Read the documentation" width="100%"></a>
</p>

## 🤝 Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Releases are described in [PUBLISHING.md](PUBLISHING.md).

## 📄 License

[Apache License 2.0](LICENSE)

---

<p align="center"><sub>Not affiliated with Mojang, Microsoft, PaperMC or Spring.</sub></p>
