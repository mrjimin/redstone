# Changelog

## 0.6.0

### Changed (breaking)
- Plugin metadata moved from `redstone { }` to a new `paper { }` block: `pluginName` is `name`, `paper` is `apiVersion`, `depend` and `softDepend` are `serverDependencies`

### Added
- `paper { }` options `website`, `prefix`, `load`, `provides`, `foliaSupported` and `permissions`
- `Reloader` and `Reloadable`: read `application.yml` and `messages.yml` again without a restart
- A clear message when a database table can no longer be updated
- CI builds an empty project with the published artifacts

## 0.5.0

### Changed (breaking)
- The Gradle plugin generates `paper-plugin.yml` instead of `plugin.yml`, so the result is a Paper plugin
- Plugins named in `depend` and `softDepend` are written under `dependencies` and joined to the classpath

### Added
- `RedstoneLoader`, a Paper `PluginLoader` that downloads the libraries

## 0.4.0

### Added
- Gradle plugin `io.github.mrjimin.redstone`: one line replaces the manual Kotlin, Shadow, dependency and `plugin.yml` setup
- `redstone { }` options, including `database()`, and the `deploy` task

### Changed
- `plugin.yml` is generated, with `main` and `libraries` filled in
- The example plugin uses the Gradle plugin and builds into `target/`

## 0.3.1 (2026-12-24)

The library code is the same as 0.3.0.

### Added
- IntelliJ plugin: a different gutter icon for beans, injected parameters and handlers, chosen under Gutter Icons
- IntelliJ plugin: code that Redstone calls is no longer reported as unused
- `./gradlew intellij` builds the plugin into `target/redstone-intellij.zip`

### Changed
- Updated the IntelliJ plugin guide and READMEs

## 0.3.0 (2026-12-24)

### Added
- `application.yml` with profiles, `@Value`, `ApplicationRunner`, `BeanPostProcessor`
- Auto-configuration and `@ConditionalOnProperty`, `@ConditionalOnMissingBean`, `@ConditionalOnClass`
- `redstone-database` replaces `redstone-exposed`: `DatabaseRepository`, `Transactions`, `itemStack`, `itemStacks` and `location` columns, automatic creation of new columns, configurable `save-interval`
- Java support
- `PlayerTable`, `PlayerRepository`, `find` and `edit` for offline players, `PlayerDataLoadedEvent`
- Player locks so that servers sharing a database behind a proxy do not overwrite each other
- `component` column
- `@ExceptionHandler`, `Messages` (`messages.yml`) and `PagedMenu`
- Chest menus with `Menu`
- `@Listener` / `@Subscribe` events with `suspend` support
- `Float`, `UUID` and `World` command arguments, `@Name`, sub command descriptions
- IntelliJ plugin for bean navigation

### Changed (breaking)
- The default configuration file is `application.yml`; database settings are under `redstone.database`
- The database module turns on by itself; `@EnableExposed` and `ExposedTemplate` are removed
- `Listener` with `@EventHandler` is replaced by `@Listener` with `@Subscribe`
- `@CommandController` and `@CommandMapping` are renamed to `@Command` and `@Execute`
- `@ExposedTable` is renamed to `@Table`
- `@ConditionalOnPlugin` is renamed to `@PluginDepend`
- `Condition.matches` receives a `ConditionContext`

## 0.2.0 (2026-12-24)

### Added
- Optional `redstone-exposed` module (SQLite, MySQL, MariaDB) with `@EnableExposed` and `@ExposedTable`
- `PlayerDataRepository` for loading and saving player data with DSL or DAO
- `String.toMMComponent()` for MiniMessage and legacy color codes
- `@Import`

### Fixed
- Korean home page used the English description in link previews

## 0.1.0 (2026-12-24)

### Added
- Dependency injection with component scanning, `@Bean`, `@Primary`, `@Qualifier`, `@Order` and `@Conditional`
- `@PostConstruct` / `@PreDestroy` lifecycle
- `@ConfigurationProperties` YAML binding
- Annotation commands with `suspend` support
- `@Scheduled` coroutine tasks
- `@ConditionalOnPlugin`
