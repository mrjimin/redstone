---
sidebar_position: 1
title: Gradle plugin
---

# Gradle plugin

`io.github.mrjimin.redstone` sets up a Paper plugin project: the build, `paper-plugin.yml` and the libraries the server downloads.

```kotlin title="build.gradle.kts"
plugins {
    id("io.github.mrjimin.redstone") version "0.5.0"
}

group = "com.example"
version = "1.0.0"
```

## What it sets up

- Kotlin and Java, with a JDK 25 toolchain and the `-parameters` flag
- the Maven Central and PaperMC repositories
- `redstone-paper`, and `paper-api` for compiling

## Options

```kotlin title="build.gradle.kts"
redstone {
    pluginName = "MyPlugin"
    main = "com.example.MyPlugin"
    paper = "26.3"
    description = "My plugin"
    authors.add("me")
    depend("LuckPerms")
    softDepend("Vault")
    database("sqlite")
    server = "/path/to/test-server"
}
```

| Option | Default | Meaning |
|---|---|---|
| `pluginName` | project name | plugin name and jar name |
| `main` | the `@RedstoneApplication` class | main class |
| `paper` | `26.3` | `paper-api` version and `api-version` |
| `description`, `authors` | empty | written to `paper-plugin.yml` |
| `depend(...)` | none | plugins that must be installed |
| `softDepend(...)` | none | plugins used when installed |
| `database(...)` | off | adds `redstone-database`; drivers `sqlite`, `mysql`, `mariadb`, all three when none is named |
| `server` | none | test server folder for `deploy` |

## Tasks

| Command | Result |
|---|---|
| `./gradlew build` | `target/<pluginName>-<version>.jar` |
| `./gradlew deploy` | builds and copies the jar into `<server>/plugins/` |
| `./gradlew clean` | removes `build/` and `target/` |

`deploy` does not delete older versions. Remove the old jar from the server when you change the version.

## Dependencies

| You write | What happens |
|---|---|
| `implementation("group:name:version")` | the server downloads it on start |
| `implementation(project(":module"))` | packed into the jar |
| `compileOnly(...)` | only used to compile; another plugin or the server provides it |

The server downloads libraries from Maven Central only. A library that exists only in another repository cannot be downloaded this way.

An API of another plugin goes in `compileOnly`, with its repository:

```kotlin title="build.gradle.kts"
redstone {
    softDepend("Vault")
}

repositories {
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
}
```

## Generated files

```yaml title="paper-plugin.yml"
name: 'MyPlugin'
version: '1.0.0'
main: 'com.example.MyPlugin'
loader: 'io.github.mrjimin.redstone.paper.loader.RedstoneLoader'
api-version: '26.3'
dependencies:
  server:
    'Vault':
      load: BEFORE
      required: false
      join-classpath: true
```

The jar also has `redstone-libraries.txt`. `RedstoneLoader` reads it when the server starts and downloads each library.

To write `paper-plugin.yml` yourself, put it in `src/main/resources/` and keep the `loader` line. The `redstone` options for that file are then ignored.

:::note
The result is a [Paper plugin](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/), which Paper still marks as experimental. It does not run on Spigot.
:::

## Problems

| Message | What to do |
|---|---|
| `No class is annotated with @RedstoneApplication` | add the annotation or set `main` |
| `More than one @RedstoneApplication class` | set `main` |
| `Set the test server folder` | set `server` before running `deploy` |
| `Unknown database driver` | use `sqlite`, `mysql` or `mariadb` |
