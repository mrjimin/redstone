---
sidebar_position: 4
title: 데이터베이스 (Exposed)
---

# 데이터베이스 (Exposed)

`redstone-database`를 추가하면 데이터베이스가 자동으로 설정돼요. 어노테이션은 필요 없어요.

## 모듈 추가

```kotlin title="build.gradle.kts"
implementation("io.github.mrjimin:redstone-database:0.3.0")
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

## 접속 설정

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
    save-interval: 300   # 플레이어 데이터 자동 저장(초)
```

## 테이블

`@Table`을 붙인 `object`는 서버가 켜질 때 만들어요. `Table`, `IntIdTable`, `UUIDTable`, `PlayerTable` 모두 돼요. Exposed의 `Table`을 직접 상속할 때는 이름이 겹치니 별칭으로 가져오세요.

```kotlin
import io.github.mrjimin.redstone.database.table.Table
import org.jetbrains.exposed.v1.core.Table as SqlTable

@Table
object Logs : SqlTable("logs") {
    val message = text("message")
}
```

## 플레이어 데이터

`PlayerTable`은 플레이어 UUID가 기본 키(`id`)인 테이블이에요. `PlayerRepository`에는 행과 객체를 바꾸는 코드만 쓰면, 접속·퇴장·`save-interval`·종료 때의 불러오기와 저장은 자동이에요.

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

| 함수 | 설명 |
|---|---|
| `points[uuid]` | 이 서버에 불러온 값, 없으면 `null` |
| `points.update(uuid) { it.copy(...) }` | 불러온 값 바꾸기 |
| `points.find(uuid)` | 오프라인 플레이어도 읽기 (`suspend`) |
| `points.edit(uuid) { it.copy(...) }` | 오프라인 플레이어도 수정. 다른 서버에 있으면 `null` (`suspend`) |
| `points.saveNow(uuid)` | 바로 저장 (`suspend`) |

여러 테이블에 걸친 데이터는 `PlayerDataRepository`를 상속해 `load`와 `save`를 직접 쓰세요. 값 객체는 불변(`val`)으로 만드세요.

## 프록시 (여러 서버가 DB 공유)

서버 A와 B가 같은 MySQL/MariaDB를 쓰면 설정 없이 안전하게 동작해요. 한 플레이어의 데이터는 잠금을 가진 서버만 읽고 쓸 수 있어요.

- 서버를 옮긴 직후에는 이전 서버가 저장을 마칠 때까지 값이 `null`일 수 있어요. 준비되면 `PlayerDataLoadedEvent`가 발생해요.
- 서버가 죽으면 `lock-seconds` 뒤에 잠금이 풀려요. 그 서버에서 저장하지 못한 변경은 사라져요.
- 서버들의 시계가 맞아야 해요(NTP).
- 같은 DB를 쓰는 서버는 같은 플러그인 이름과 테이블 구조를 써야 해요.

```kotlin
@Subscribe
fun onLoaded(event: PlayerDataLoadedEvent) {
    val points = points[event.player.uniqueId]
}
```

## 직접 쿼리

`DatabaseRepository`를 상속하고 `query { }` 안에서 DSL이나 DAO를 그대로 쓰세요. 백그라운드 스레드의 트랜잭션에서 실행돼요.

```kotlin
@Repository
class RankingRepository : DatabaseRepository() {
    suspend fun top(limit: Int) = query {
        Points.selectAll().orderBy(Points.amount, SortOrder.DESC).limit(limit).map { it[Points.id].value }
    }
}
```

## 마인크래프트 타입

`Location`과 아이템은 컬럼으로 바로 선언해요. DSL과 DAO에서 똑같이 쓸 수 있어요.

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

## 컬럼 추가

테이블에 컬럼을 더하면 서버가 켜질 때 DB에도 추가돼요. 기존 행이 있으니 `default(...)`나 `nullable()`을 붙이세요. 컬럼의 타입 변경, 이름 변경, 삭제는 하지 않아요.
