---
sidebar_position: 4
title: 데이터베이스 (Exposed)
---

# 데이터베이스 (Exposed)

`redstone-exposed`는 SQLite, MySQL, MariaDB를 위한 선택 모듈이에요.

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

`execute`는 백그라운드 스레드에서 실행해요. `executeBlocking`은 시작과 종료할 때만 쓰세요. 접속 설정은 플러그인 폴더의 `database.yml`에 있어요.

`@ExposedTable`을 붙인 테이블은 시작할 때 없으면 만들어요. 기존 테이블에 열을 추가하지는 않아요.

## 플레이어 데이터

`PlayerDataRepository<T>`를 상속하고 `load`, `create`, `save`를 구현하면 접속 전에 불러오고, 나갈 때·5분마다·종료할 때 저장해요. `load`와 `save` 안에서는 DSL과 DAO를 모두 쓸 수 있어요. `T`는 `val`만 가진 data class로 만들고 `update`로 바꾸세요. 여러 서버가 같은 DB를 함께 쓰는 구성은 아직 지원하지 않아요.

```kotlin
@Repository
class VisitRepository(exposed: ExposedTemplate) : PlayerDataRepository<VisitData>(exposed) {
    override fun JdbcTransaction.load(uuid: UUID): VisitData? = ...
    override fun create(uuid: UUID) = VisitData()
    override fun JdbcTransaction.save(uuid: UUID, data: VisitData) { ... }
}

visits.update(player.uniqueId) { it.copy(count = it.count + 1) }
```
