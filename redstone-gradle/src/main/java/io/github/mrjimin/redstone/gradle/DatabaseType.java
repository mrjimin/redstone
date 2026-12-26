package io.github.mrjimin.redstone.gradle;

/** A database Redstone ships a driver for. In {@code redstone { }}: {@code sqlite}, {@code mysql}, {@code mariadb}, {@code postgresql}. */
public enum DatabaseType {
    SQLITE(0, ""),
    MYSQL(3306, "root"),
    MARIADB(3306, "root"),
    POSTGRESQL(5432, "postgres");

    final int defaultPort;
    final String defaultUsername;

    DatabaseType(int defaultPort, String defaultUsername) {
        this.defaultPort = defaultPort;
        this.defaultUsername = defaultUsername;
    }

    String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
