package io.github.mrjimin.redstone.gradle;

import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;

/**
 * Default connection settings. The server owner can change each of them in application.yml.
 * There is no password here, so that it never ends up in the jar or in git.
 */
public abstract class DatabaseSettings {
    /** SQLite file in the plugin folder. */
    public abstract Property<String> getFile();

    public abstract Property<String> getHost();

    /** Left out: 3306 for MySQL and MariaDB, 5432 for PostgreSQL. */
    public abstract Property<Integer> getPort();

    /** Name of the database on the server. */
    public abstract Property<String> getDatabaseName();

    /** Left out: {@code root} for MySQL and MariaDB, {@code postgres} for PostgreSQL. */
    public abstract Property<String> getUsername();

    /** Most connections of the pool. SQLite always uses one. */
    public abstract Property<Integer> getPoolSize();

    /** Connections kept open while idle. */
    public abstract Property<Integer> getMinimumIdle();

    /** Seconds to wait for a connection. */
    public abstract Property<Integer> getConnectionTimeout();

    /** Seconds after which a connection is replaced. */
    public abstract Property<Integer> getMaxLifetime();

    /** Seconds between automatic saves of player data. */
    public abstract Property<Integer> getSaveInterval();

    /** Seconds a player stays locked after a server stops responding. */
    public abstract Property<Integer> getLockSeconds();

    /** Options of the JDBC driver, such as {@code useSSL}. */
    public abstract MapProperty<String, String> getProperties();
}
