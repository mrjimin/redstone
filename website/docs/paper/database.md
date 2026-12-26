---
sidebar_position: 4
title: Database (Exposed)
---

# Database (Exposed)

Add `redstone-database` and the database is configured automatically. No annotation is needed.

## Add the module

```kotlin title="build.gradle.kts"
redstone {
    database(sqlite)   // or mysql, mariadb, postgresql
}
```

This adds the module, Exposed and the drivers to the build and to the downloaded libraries.

## Connection

Write the defaults in `redstone { }` ([Gradle plugin](../tools/gradle.md#database)). Values that differ per server, and the password, go in `application.yml`.

```yaml title="application.yml"
redstone:
  database:
    type: sqlite      # sqlite, mysql, mariadb, postgresql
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

Without `port` and `username`, the usual ones of the type are used: 3306 and `root` for MySQL and MariaDB, 5432 and `postgres` for PostgreSQL. With PostgreSQL, create the `database` on the server first.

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

Servers A and B sharing one MySQL, MariaDB or PostgreSQL are safe without configuration. Only the server holding the lock of a player reads and writes their data.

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

## Statistics and cooldowns

With `redstone-database`, [statistics](./leaderboards.md) and cooldowns are saved in the database instead of the `data/*.tsv` files. There is nothing to set.

- Servers that share the database share leaderboards and cooldowns. Each plugin has its own.
- A cooldown is written at once and read when a player joins. What other servers did is read every `sync-interval` (30 seconds).
- The values of existing files move to the database on the first start, and the files get `.migrated` added to their names. Values the database already has are kept.

```yaml
redstone:
  database:
    sync-interval: 30
```
