<p align="center">
  <a href="https://mrjimin.github.io/redstone/ko/"><img src="assets/banner.ko.png" alt="Redstone" width="100%"></a>
</p>

<p align="center">
  <a href="https://github.com/mrjimin/redstone/actions/workflows/build.yml"><img src="https://github.com/mrjimin/redstone/actions/workflows/build.yml/badge.svg" alt="build"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge" alt="Kotlin 2.4">
  <img src="https://img.shields.io/badge/Java-25-f89820?style=for-the-badge" alt="Java 25">
  <img src="https://img.shields.io/badge/Paper-26.3-ff3b2f?style=for-the-badge" alt="Paper 26.3">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache--2.0-6db33f?style=for-the-badge" alt="License Apache-2.0"></a>
  <a href="https://plugins.gradle.org/plugin/io.github.mrjimin.redstone"><img src="https://img.shields.io/gradle-plugin-portal/v/io.github.mrjimin.redstone?style=for-the-badge&label=Gradle%20Plugin" alt="Gradle plugin"></a>
  <a href="https://plugins.jetbrains.com/plugin/37711-redstone"><img src="https://img.shields.io/jetbrains/plugin/v/37711?style=for-the-badge&label=IntelliJ%20Plugin" alt="IntelliJ plugin"></a>
</p>

<p align="center">
  <a href="https://mrjimin.github.io/redstone/ko/">문서</a> ·
  <a href="#빠른-시작">빠른 시작</a> ·
  <a href="redstone-example">예제</a> ·
  <a href="CHANGELOG.md">변경 내역</a>
</p>

<p align="center"><a href="README.md">English</a> · <a href="README.ko.md">한국어</a></p>

---

**Redstone**은 Paper 플러그인을 위한 Spring 스타일 프레임워크예요. 클래스를 만들고 어노테이션만 붙이면 생성, 연결, 등록은 프레임워크가 해요.

## 기능

| 기능 | 어노테이션 |
|---|---|
| 의존성 주입 | `@Component` `@Service` `@Repository` `@Bean` |
| 생명주기 | `@PostConstruct` `@PreDestroy` |
| 타입 안전 설정 | `application.yml` `@Value` `@ConfigurationProperties` |
| 자동 설정 | 의존성만 추가 |
| Java 지원 | [문서](https://mrjimin.github.io/redstone/ko/docs/java) |
| 이벤트 | `@Listener` `@Subscribe` |
| 인벤토리 메뉴 | `Menu` `PagedMenu` |
| 다국어 메시지, 에러 처리 | `@Lang` `@ExceptionHandler` |
| 자동완성 명령어 | `@Command` `@Execute` |
| 코루틴 스케줄러 | `@Scheduled` |
| 조건부 빈 | `@PluginDepend` `@Conditional` |
| 데이터베이스, 플레이어 데이터 (선택 모듈) | `DatabaseRepository` `PlayerRepository` `PlayerTable` `@Table` |

## 빠른 시작

```kotlin
plugins {
    id("io.github.mrjimin.redstone") version "1.0.0"
}
```

빌드 파일은 이게 전부예요. `paper-plugin.yml`은 자동으로 만들어져요. **[시작하기](https://mrjimin.github.io/redstone/ko/docs/getting-started)**를 참고하세요.

```kotlin
@RedstoneApplication
class MyPlugin : RedstonePlugin()

@ConfigurationProperties(prefix = "greeting")
data class GreetingProperties(val message: String = "Hello")

@Service
class GreetingService(private val properties: GreetingProperties) {
    fun greet(name: String) = "${properties.message}, $name!"
}

@Command("greet")
class GreetCommand(private val greetings: GreetingService) {
    @Execute
    fun greet(sender: CommandSender) = sender.sendMessage(greetings.greet(sender.name))
}
```

<details>
<summary><b>시작 로그</b></summary>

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

## 모듈

| 모듈 | 역할 |
|---|---|
| [`redstone-core`](redstone-core) | 컨테이너, 스캔, 설정 바인딩 |
| [`redstone-paper`](redstone-paper) | 플러그인 기반 클래스, 명령어, 리스너, 스케줄러 |
| [`redstone-database`](redstone-database) | Exposed 데이터베이스 지원 (선택) |
| [`redstone-test`](redstone-test) | 가짜 서버 테스트 (선택) |
| [`redstone-gradle`](redstone-gradle) | Gradle 플러그인: 빌드 설정과 `paper-plugin.yml` |
| [`redstone-example`](redstone-example) | 예제 플러그인 |

## IntelliJ 플러그인

Bean 옆에 거터 아이콘을 표시하고, 잘못된 "사용되지 않음" 경고를 없애요. **Settings → Plugins → Marketplace**에서 **[Redstone](https://plugins.jetbrains.com/plugin/37711-redstone)**을 설치하세요. [플러그인 안내](https://mrjimin.github.io/redstone/ko/docs/tools/intellij)를 참고하세요.

## 기여

[CONTRIBUTING.md](CONTRIBUTING.md)를 참고하세요. 배포 방법은 [PUBLISHING.md](PUBLISHING.md)에 있어요.

## 라이선스

[Apache License 2.0](LICENSE)

---

<p align="center"><sub>Mojang, Microsoft, PaperMC, Spring과 관계없는 프로젝트예요.</sub></p>
