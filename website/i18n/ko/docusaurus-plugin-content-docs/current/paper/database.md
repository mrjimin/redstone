---
sidebar_position: 4
title: 데이터베이스 (Exposed)
---

# 데이터베이스 (Exposed)

`redstone-database`를 추가하면 데이터베이스가 자동으로 설정돼요. 어노테이션은 필요 없어요.

## 모듈 추가

```kotlin title="build.gradle.kts"
redstone {
    database(sqlite)   // 또는 mysql, mariadb, postgresql
}
```

모듈, Exposed, 드라이버가 빌드와 서버가 내려받는 라이브러리에 함께 추가돼요.

## 접속 설정

기본값은 `redstone { }`에 적고([Gradle 플러그인](../tools/gradle.md#database)), 서버마다 다른 값과 비밀번호는 `application.yml`에 적어요.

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
    save-interval: 300   # 플레이어 데이터 자동 저장(초)
```

`port`와 `username`을 비워 두면 종류에 맞는 값을 써요. MySQL/MariaDB는 3306과 `root`, PostgreSQL은 5432와 `postgres`예요. PostgreSQL에서는 `database`를 서버에 미리 만들어 두세요.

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

서버 A와 B가 같은 MySQL/MariaDB/PostgreSQL를 쓰면 설정 없이 안전하게 동작해요. 한 플레이어의 데이터는 잠금을 가진 서버만 읽고 쓸 수 있어요.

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

## 통계와 쿨타임

`redstone-database`를 쓰면 [통계](./leaderboards.md)와 쿨타임이 `data/*.tsv` 파일 대신 DB에 저장돼요. 따로 설정할 것은 없어요.

- 같은 DB를 쓰는 서버는 리더보드와 쿨타임을 함께 써요. 플러그인마다 따로예요.
- 쿨타임은 바로 저장하고, 플레이어가 접속할 때 읽어요. 다른 서버의 값은 `sync-interval`(기본 30초)마다 읽어요.
- 기존 파일의 값은 처음 시작할 때 DB로 옮기고, 파일 이름에 `.migrated`를 붙여요. DB에 이미 있는 값은 덮어쓰지 않아요.

```yaml
redstone:
  database:
    sync-interval: 30
```
