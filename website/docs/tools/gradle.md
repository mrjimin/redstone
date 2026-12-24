---
sidebar_position: 1
title: Gradle plugin
---

# Gradle plugin

`io.github.mrjimin.redstone` sets up a Paper plugin project: the build, `paper-plugin.yml` and the libraries the server downloads.

```kotlin title="build.gradle.kts"
plugins {
    id("io.github.mrjimin.redstone") version "0.6.0"
}

group = "com.example"
version = "1.0.0"
```

## What it sets up

- Kotlin and Java, with a JDK 25 toolchain and the `-parameters` flag
- the Maven Central and PaperMC repositories
- `redstone-paper`, and `paper-api` for compiling

## Options

The plugin has two blocks: `redstone { }` for how the project is built, and `paper { }` for what goes in `paper-plugin.yml`.

```kotlin title="build.gradle.kts"
redstone {
    database("sqlite")
    server = "/path/to/test-server"
}

paper {
    name = "MyPlugin"
    apiVersion = "26.3"
    description = "My plugin"
    authors.add("me")
    website = "https://example.com"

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
}
```

## redstone

| Option | Default | Meaning |
|---|---|---|
| `database(...)` | off | adds `redstone-database`; drivers `sqlite`, `mysql`, `mariadb`, all three when none is named |
| `server` | none | test server folder for `deploy` |

## paper

Every value is optional. The block is modelled on [plugin-yml](https://github.com/eldoriarpg/plugin-yml).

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
| `foliaSupported` | `false` | see the note below |
| `serverDependencies` | none | other plugins |
| `permissions` | none | permissions of this plugin |

:::caution
`foliaSupported = true` only writes `folia-supported`. Redstone uses the Bukkit scheduler and does not work on Folia yet.
:::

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
paper {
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

To write `paper-plugin.yml` yourself, put it in `src/main/resources/` and keep the `loader` line. The `paper` block is then ignored for that file.

:::note
The result is a [Paper plugin](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/), which Paper still marks as experimental. It does not run on Spigot.
:::

## Moving from 0.5

| 0.5 | 0.6 |
|---|---|
| `pluginName = "X"` | `paper { name = "X" }` |
| `main`, `description`, `authors` | the same names in `paper { }` |
| `paper = "26.3"` | `paper { apiVersion = "26.3" }` |
| `depend("A")` | `paper { serverDependencies { register("A") } }` |
| `softDepend("A")` | `paper { serverDependencies { register("A") { required = false } } }` |

## Problems

| Message | What to do |
|---|---|
| `No class is annotated with @RedstoneApplication` | add the annotation or set `paper { main }` |
| `More than one @RedstoneApplication class` | set `paper { main }` |
| `Set the test server folder` | set `server` before running `deploy` |
| `Unknown database driver` | use `sqlite`, `mysql` or `mariadb` |
| `paper { }: ... use one of ...` | change the value to one of the listed ones |
