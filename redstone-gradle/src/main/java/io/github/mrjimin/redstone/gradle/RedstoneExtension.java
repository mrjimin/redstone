package io.github.mrjimin.redstone.gradle;

import org.gradle.api.Action;
import org.gradle.api.NamedDomainObjectContainer;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Nested;

/** The {@code redstone { }} block. Every value is optional. */
public abstract class RedstoneExtension {
    // paper-plugin.yml

    public abstract Property<String> getName();

    public abstract Property<String> getVersion();

    /** Found from {@code @RedstoneApplication} when not set. */
    public abstract Property<String> getMain();

    /** Also selects the paper-api version. */
    public abstract Property<String> getApiVersion();

    public abstract Property<String> getDescription();

    public abstract ListProperty<String> getAuthors();

    public abstract Property<String> getWebsite();

    public abstract Property<String> getPrefix();

    /** {@code STARTUP} or {@code POSTWORLD}. */
    public abstract Property<String> getLoad();

    public abstract ListProperty<String> getProvides();

    /** Lets Folia load the plugin. The support of Redstone for Folia is experimental. */
    public abstract Property<Boolean> getFoliaSupported();

    public abstract NamedDomainObjectContainer<PaperDependency> getServerDependencies();

    public abstract NamedDomainObjectContainer<PaperPermission> getPermissions();

    public void serverDependencies(Action<? super NamedDomainObjectContainer<PaperDependency>> action) {
        action.execute(getServerDependencies());
    }

    public void permissions(Action<? super NamedDomainObjectContainer<PaperPermission>> action) {
        action.execute(getPermissions());
    }

    // Settings: the defaults of application.yml

    /** Language of the console and the last fallback, such as {@code ko_kr}. */
    public abstract Property<String> getLanguage();

    /** Whether players see the language of their game client. */
    public abstract Property<Boolean> getUseClientLocale();

    @Nested
    public abstract DatabaseSettings getDatabaseSettings();

    public abstract ListProperty<DatabaseType> getDrivers();

    public abstract Property<Boolean> getUseDatabase();

    public DatabaseType getSqlite() {
        return DatabaseType.SQLITE;
    }

    public DatabaseType getMysql() {
        return DatabaseType.MYSQL;
    }

    public DatabaseType getMariadb() {
        return DatabaseType.MARIADB;
    }

    public DatabaseType getPostgresql() {
        return DatabaseType.POSTGRESQL;
    }

    /** Adds redstone-database with every driver. SQLite is used until the settings say otherwise. */
    public void database() {
        database(DatabaseType.values());
    }

    /** Adds redstone-database with only the given drivers. The first one is the default type. */
    public void database(DatabaseType... types) {
        getUseDatabase().set(true);
        getDrivers().addAll(types.length == 0 ? DatabaseType.values() : types);
    }

    public void database(DatabaseType type, Action<? super DatabaseSettings> action) {
        database(new DatabaseType[] {type});
        action.execute(getDatabaseSettings());
    }

    public abstract Property<Boolean> getUseNms();

    /** Adds redstone-nms with the module of each supported version, for client items and packet menus. */
    public void nms() {
        getUseNms().set(true);
    }

    // Development

    public abstract Property<Boolean> getUseTest();

    /** Adds redstone-test, MockBukkit and Kotlin Test, and runs the tests against the plugin jar. */
    public void test() {
        getUseTest().set(true);
    }

    /** Test server folder for the {@code deploy} task. */
    public abstract Property<String> getServer();
}
