# Changelog

## 0.2.0 (unreleased)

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
