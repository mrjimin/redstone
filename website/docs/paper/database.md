---
sidebar_position: 4
title: Database (Exposed)
---

# Database (Exposed)

Add `redstone-database` and the database is configured automatically. No annotation is needed.

## Add the module

```kotlin title="build.gradle.kts"
implementation("io.github.mrjimin:redstone-database:0.3.1")
compileOnly("org.jetbrains.exposed:exposed-core:1.6.1")
compileOnly("org.jetbrains.exposed:exposed-jdbc:1.6.1")
compileOnly("org.jetbrains.exposed:exposed-dao:1.6.1")
```

```yaml title="plugin.yml"
libraries:
  - org.jetbrains.exposed:exposed-core:1.6.1
  - org.jetbrains.exposed:exposed-jdbc:1.6.1
  - org.jetbrains.exposed:exposed-dao:1.6.1
  - com.zaxxer:HikariCP:7.1.0
  - org.xerial:sqlite-jdbc:3.53.2.0                # SQLite
  - com.mysql:mysql-connector-j:9.7.0              # MySQL
  - org.mariadb.jdbc:mariadb-java-client:3.5.11    # MariaDB
```

## Connection

```yaml title="application.yml"
redstone:
  datasource:
    type: sqlite      # sqlite, mysql, mariadb
    file: data.db     # sqlite
    host: localhost
    port: 3306
    database: minecraft
    username: root
    password: ""
    pool-size: 10
    lock-seconds: 30
    save-interval: 300   # seconds between player data saves
```

## Tables

An `object` annotated with `@Table` is created at startup. `Table`, `IntIdTable`, `UUIDTable` and `PlayerTable` all work. Import Exposed's `Table` with an alias when you extend it, because the names clash.

```kotlin
import io.github.mrjimin.redstone.database.table.Table
import org.jetbrains.exposed.v1.core.Table as SqlTable

@Table
object Logs : SqlTable("logs") {
    val message = text("message")
}
```

## Player data

A `PlayerTable` uses the player UUID as its primary key (`id`). A `PlayerRepository` only maps rows to objects; loading and saving at join, quit, every `save-interval` and shutdown are automatic.

```kotlin
@Table
object Points : PlayerTable("points") {
    val amount = integer("amount").default(0)
}

data class Point(val amount: Int = 0)

@Repository
class PointRepository : PlayerRepository<Point>(Points) {
    override fun create(uuid: UUID) = Point()
    override fun read(row: ResultRow) = Point(row[Points.amount])
    override fun write(row: UpdateBuilder<*>, data: Point) {
        row[Points.amount] = data.amount
    }
}
```

| Function | Description |
|---|---|
| `points[uuid]` | Value loaded on this server, or `null` |
| `points.update(uuid) { it.copy(...) }` | Changes the loaded value |
| `points.find(uuid)` | Reads offline players too (`suspend`) |
| `points.edit(uuid) { it.copy(...) }` | Changes offline players too; `null` while on another server (`suspend`) |
| `points.saveNow(uuid)` | Saves now (`suspend`) |

For data spread over several tables, extend `PlayerDataRepository` and write `load` and `save`. Keep the value object immutable.

## Proxies (servers sharing a database)

Servers A and B sharing one MySQL or MariaDB are safe without configuration. Only the server holding the lock of a player reads and writes their data.

- Right after a server switch the value can be `null` until the previous server has saved. `PlayerDataLoadedEvent` fires when it is ready.
- The lock of a dead server expires after `lock-seconds`. Changes it had not saved are lost.
- The server clocks must be synchronized (NTP).
- Servers sharing data must use the same plugin name and table layout.

```kotlin
@Subscribe
fun onLoaded(event: PlayerDataLoadedEvent) {
    val points = points[event.player.uniqueId]
}
```

## Queries

Extend `DatabaseRepository` and use DSL or DAO inside `query { }`, which runs a transaction on a background thread.

```kotlin
@Repository
class RankingRepository : DatabaseRepository() {
    suspend fun top(limit: Int) = query {
        Points.selectAll().orderBy(Points.amount, SortOrder.DESC).limit(limit).map { it[Points.id].value }
    }
}
```

## Minecraft types

Declare locations and items as columns. They work with both DSL and DAO.

```kotlin
@Table
object Kits : IntIdTable("kits") {
    val name = varchar("name", 32)
    val spawn = location("spawn").nullable()
    val icon = itemStack("icon")
    val contents = itemStacks("contents")
    val title = component("title")
}
```

## Adding columns

A column added to a table is added to the database on the next start. Give it `default(...)` or `nullable()` because rows already exist. Column types and names are never changed and columns are never dropped.
