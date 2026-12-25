---
sidebar_position: 1
title: Gradle plugin
---

# Gradle plugin

`io.github.mrjimin.redstone` sets up a Paper plugin project: the build, `paper-plugin.yml` and the libraries the server downloads.

```kotlin title="build.gradle.kts"
plugins {
    id("io.github.mrjimin.redstone") version "1.0.0"
}

group = "com.example"
version = "1.0.0"
```

The plugin is published on the [Gradle Plugin Portal](https://plugins.gradle.org/plugin/io.github.mrjimin.redstone).

## What it sets up

- Kotlin and Java, with a JDK 25 toolchain and the `-parameters` flag
- the Maven Central and PaperMC repositories
- `redstone-paper`, and `paper-api` for compiling

## Options

Everything goes in one `redstone { }` block, and every line is optional.

```kotlin title="build.gradle.kts"
redstone {
    // paper-plugin.yml
    name = "MyPlugin"
    apiVersion = "26.3"
    description = "My plugin"
    authors.add("me")

    serverDependencies {
        register("LuckPerms")
        register("Vault") { required = false }
    }
    permissions {
        register("myplugin.reload") {
            description = "Reload the configuration"
            default = "op"
        }
    }

    // defaults of application.yml
    language = "ko_kr"
    database(mysql) {
        host = "localhost"
        databaseName = "minecraft"
        poolSize = 10
    }

    // development
    server = "/path/to/test-server"
}
```

| Option | Default | Meaning |
|---|---|---|
| `name` | project name | plugin name and jar name |
| `version` | project version | plugin version and jar version |
| `main` | the `@RedstoneApplication` class | main class |
| `apiVersion` | `26.3` | `api-version` and the `paper-api` version |
| `description`, `authors`, `website` | none | shown by the server |
| `prefix` | none | name used in log lines |
| `load` | server default | `STARTUP` or `POSTWORLD` |
| `provides` | none | plugin names this one stands in for |
| `foliaSupported` | `false` | only writes `folia-supported`. Redstone does not work on Folia yet |
| `serverDependencies` | none | other plugins |
| `permissions` | none | permissions of this plugin |
| `language` | `en_us` | language of the console and of languages without a file |
| `useClientLocale` | `true` | show each player the language of their game |
| `database(...)` | off | adds the database module, see below |
| `server` | none | test server folder for `deploy` |
| `test()` | off | adds [`redstone-test`](./testing.md) and runs the tests against the plugin jar |

## database

```kotlin
database()                  // all drivers, SQLite by default
database(sqlite, mariadb)   // only these, the first is the default
database(mysql) { }         // with default settings
```

| Option | Default |
|---|---|
| `file` | `data.db` |
| `host`, `port` | `localhost`, `3306` |
| `databaseName`, `username` | `minecraft`, `root` |
| `poolSize` | `10` |
| `minimumIdle` | same as `poolSize` |
| `connectionTimeout`, `maxLifetime` (seconds) | `30`, `1800` |
| `saveInterval`, `lockSeconds` (seconds) | `300`, `30` |
| `properties` | `properties.put("useSSL", "false")` |

There is no password here. Write it in the `application.yml` of the server, so that it never ends up in the jar or in git.

### serverDependencies

| Option | Default | Meaning |
|---|---|---|
| `required` | `true` | the plugin must be installed |
| `load` | `BEFORE` | `BEFORE`: it loads first. `AFTER`: yours loads first. `OMIT`: no order |
| `joinClasspath` | `true` | your code can use its classes |

### permissions

| Option | Default | Meaning |
|---|---|---|
| `description` | none | what it allows |
| `default` | server default | `"true"`, `"false"`, `"op"` or `"not op"` |
| `children` | none | `children.put("other.permission", true)` |

## Tasks

| Command | Result |
|---|---|
| `./gradlew build` | `target/<name>-<version>.jar` |
| `./gradlew deploy` | builds and copies the jar into `<server>/plugins/` |
| `./gradlew clean` | removes `build/` and `target/` |

`deploy` removes other versions of the same plugin from that folder, such as `Shop-0.1.0.jar` when it copies `Shop-0.2.0.jar`.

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
    serverDependencies {
        register("Vault") { required = false }
    }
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

To write `paper-plugin.yml` yourself, put it in `src/main/resources/` and keep the `loader` line. The plugin metadata of `redstone { }` is then ignored for that file.

:::note
The result is a [Paper plugin](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/), which Paper still marks as experimental. It does not run on Spigot.
:::

## Moving from 0.6

| 0.6 | 1.0 |
|---|---|
| `paper { name = "X" }` | `redstone { name = "X" }` |
| `database("sqlite")` | `database(sqlite)` |

## Problems

| Message | What to do |
|---|---|
| `No class is annotated with @RedstoneApplication` | add the annotation or set `redstone { main }` |
| `More than one @RedstoneApplication class` | set `redstone { main }` |
| `Set the test server folder` | set `server` before running `deploy` |
| `redstone { }: ... use one of ...` | change the value to one of the listed ones |
