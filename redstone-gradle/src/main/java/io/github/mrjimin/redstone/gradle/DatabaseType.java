package io.github.mrjimin.redstone.gradle;

/** A database Redstone ships a driver for. In {@code redstone { }}: {@code sqlite}, {@code mysql}, {@code mariadb}. */
public enum DatabaseType {
    SQLITE,
    MYSQL,
    MARIADB;

    String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
