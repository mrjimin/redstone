package io.github.mrjimin.redstone.database

enum class DatabaseType(internal val defaultPort: Int, internal val defaultUsername: String) {
    SQLITE(0, ""),
    MYSQL(3306, "root"),
    MARIADB(3306, "root"),
    POSTGRESQL(5432, "postgres"),
}
