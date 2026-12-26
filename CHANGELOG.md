# Changelog

## 2.2.0 (unreleased)

### Added
- PostgreSQL: `redstone { database(postgresql) }` and `type: postgresql`
- With `redstone-database`, statistics and cooldowns are saved in the database and shared by servers. Files move there on the first start. `redstone.database.sync-interval`
- `Stats.share` and `Cooldowns.share` for a storage of your own
- Sidebars from `sidebars/<id>.yml`: animations, a board for each condition, numbers hidden or replaced, and a toggle command. `Sidebars.choose`, `toggle` and `setVisible`
- The player list from `tab.yml`: header and footer, prefix and suffix, sorting by group, name tags and a number beside names. `Tabs`
- With `redstone-nms`, sidebars are drawn with packets and work on Folia
- `%online%`, `%max_players%`, `%ping%` and `%world%` without PlaceholderAPI

### Changed
- `port` and `username` of the database have no fixed default: each type uses its usual one. `DatabaseProperties.port` is 0 and `username` is empty when they are not set
- `database()` without types also downloads the PostgreSQL driver on the server
- `Sidebars.hide` goes back to the YAML boards, and an `NmsAdapter` of your own needs `scoreboard`
- Names of statistics have up to 64 characters and cooldown keys up to 191

## 2.1.0 (2026-12-27)

### Added
- Packet menus can be anvils, blast furnaces, smokers, crafting tables, enchanting tables, grindstones, cartography tables, looms, smithing tables, stonecutters, beacons and merchants

### Changed
- The classes of `redstone-nms` moved into the packages `adapter`, `packet` and `menu`. Code that imports them needs the new names

## 2.0.0 (2026-12-27)

### Changed (breaking)
- The settings of a plugin are in `config.yml`; `application.yml` holds `redstone.*` only. `@ConfigurationProperties` reads `config.yml` by default
- `MenuView.item` and `button`, and the icons of `PagedMenu`, take a `RedstoneItem` instead of an `ItemStack`

### Added
- Event bus: `RedstoneEvent`, `EventBus` and `@Subscribe` for them, apart from Bukkit events. Menus publish `MenuOpenEvent`, `MenuClickEvent` and `MenuCloseEvent`
- Packet menus with `redstone-nms` (`packet: true`): no server inventory, titles change without reopening, and the player inventory can be used
- Menus: `update_interval`, animated `frames` and titles
- `redstone-nms` picks a module for the server version (`redstone-nms-v26_3`)
- `redstone-nms` (Minecraft 26.3): items with `client_bound` look different to players than what the server stores. Add it with `redstone { nms() }`
- Items: `@Item` classes and functions, `items.yml`, click, hit and drop handlers, `@ItemFactory` and `ItemRegistry`
- `RedstoneItem` as a command argument type
- `MenuView.fill`
- `Economy` through Vault and VaultUnlocked
- `@Placeholder` for PlaceholderAPI; `redstone { }` declares PlaceholderAPI as an optional dependency
- `@Confirm`, `@Daily`, and `OfflinePlayer`, `Material`, `Enchantment` and `Duration` arguments
- `Prompts` for chat input and confirm menus, `Menu.onClose`
- `@ActionBar`, `@Title`, `@Bossbar`, `Screens` and `Sidebars`
- `dataKey` for persistent data
- Players can choose a language, `Messages.broadcast`, and language files in folders
- `ItemRegistry.refresh`
- Experimental Folia support
- Scripts: requirements and actions in YAML, with `@ScriptAction` and `@ScriptRequirement`
- YAML menus in `menus/`: their own commands, inventory types, priorities and pages of leaderboards, players, items or lists
- `%name%` placeholders in the texts of the plugin, without PlaceholderAPI
- Every data component of items in `components`, `skull_owner`, and item files in `items/`
- Cooldowns of commands, items and scripts stay after a restart; `Cooldowns`
- `Stats` with daily, weekly, monthly and total leaderboards, and their placeholders

## 1.0.0

The first stable release. From here on, breaking changes only come with a new major version.

### Changed (breaking)
- `messages.yml` is replaced by `lang/<locale>.yml`
- `CommandMessages` is removed: write `redstone.command.*` keys in the language files
- The `paper { }` block is merged into `redstone { }`
- `database("sqlite")` is now `database(sqlite)`

### Added
- `redstone-test`: test commands, menus, events, messages and the database on a mock server with `redstone { test() }`
- A player whose language has no text reads English
- A warning lists the keys that a language file lacks
- Command descriptions may be keys of the language files
- `deploy` removes older versions of the plugin from the test server
- `@Lang` interfaces: typed messages with `{name}` placeholders
- `@ReloadCommand`: a reload sub command with permission and messages
- `CommandException` takes a `Component`, and color codes work in its text
- `@Lang` functions can return `List<Component>` for YAML lists, and `Messages.lines`
- Each player reads the language of their game, set by `redstone.lang.default` and `use-client-locale`
- PlaceholderAPI placeholders work in messages when the plugin is installed
- Built-in command messages in Korean and English
- `application.yml` is created even when the plugin ships none, and `redstone { }` sets its defaults: `language`, `useClientLocale` and `database`
- Database settings `minimum-idle`, `connection-timeout`, `max-lifetime` and `properties`
- Text settings accept numbers, such as `password: 1234`

### Fixed
- A plugin in the default package found no beans
- Documentation and example used `redstone.datasource`; the key is `redstone.database`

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
