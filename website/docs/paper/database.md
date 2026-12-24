---
sidebar_position: 4
title: Database (Exposed)
---

# Database (Exposed)

`redstone-exposed` is an optional module for SQLite, MySQL and MariaDB.

```kotlin title="build.gradle.kts"
implementation("io.github.mrjimin:redstone-exposed:0.2.0")
compileOnly("org.jetbrains.exposed:exposed-core:1.6.1")
compileOnly("org.jetbrains.exposed:exposed-jdbc:1.6.1")
compileOnly("org.jetbrains.exposed:exposed-dao:1.6.1") // DAO
```

```yaml title="plugin.yml"
libraries:
  - org.jetbrains.exposed:exposed-core:1.6.1
  - org.jetbrains.exposed:exposed-jdbc:1.6.1
  - org.jetbrains.exposed:exposed-dao:1.6.1 # DAO
  - com.zaxxer:HikariCP:7.1.0
  - org.xerial:sqlite-jdbc:3.53.2.0
  - com.mysql:mysql-connector-j:9.7.0
  - org.mariadb.jdbc:mariadb-java-client:3.5.11
```

```kotlin
@RedstoneApplication
@EnableExposed
class MyPlugin : RedstonePlugin()

@ExposedTable
object Users : Table("users") {
    val name = varchar("name", 16)
}

@Repository
class UserRepository(private val exposed: ExposedTemplate) {
    suspend fun count(): Long = exposed.execute { Users.selectAll().count() }
}
```

`execute` runs on a background thread. Use `executeBlocking` only at startup and shutdown. Connection settings are in `database.yml` in the plugin folder.

Tables annotated with `@ExposedTable` are created at startup if missing. Columns are not added to existing tables.

## Player data

Extend `PlayerDataRepository<T>` and implement `load`, `create` and `save`. Data is loaded before the player joins and saved on quit, every 5 minutes and on shutdown. Both DSL and DAO work inside `load` and `save`. Make `T` a data class of `val`s and change it with `update`. Sharing one database between several servers is not supported yet.

```kotlin
@Repository
class VisitRepository(exposed: ExposedTemplate) : PlayerDataRepository<VisitData>(exposed) {
    override fun JdbcTransaction.load(uuid: UUID): VisitData? = ...
    override fun create(uuid: UUID) = VisitData()
    override fun JdbcTransaction.save(uuid: UUID, data: VisitData) { ... }
}

visits.update(player.uniqueId) { it.copy(count = it.count + 1) }
```
