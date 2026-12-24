package io.github.mrjimin.redstone.gradle;

import java.util.List;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;

/** The {@code redstone { }} block. Every value is optional. */
public abstract class RedstoneExtension {
    /** Plugin name in paper-plugin.yml. Defaults to the project name. */
    public abstract Property<String> getPluginName();

    /** Main class. Found from {@code @RedstoneApplication} when not set. */
    public abstract Property<String> getMain();

    /** Paper version, used for paper-api and api-version. */
    public abstract Property<String> getPaper();

    public abstract Property<String> getDescription();

    public abstract ListProperty<String> getAuthors();

    /** Test server folder for the {@code deploy} task. */
    public abstract Property<String> getServer();

    public abstract ListProperty<String> getDepends();

    public abstract ListProperty<String> getSoftDepends();

    public abstract ListProperty<String> getDrivers();

    public abstract Property<Boolean> getUseDatabase();

    public void depend(String... plugins) {
        getDepends().addAll(plugins);
    }

    public void softDepend(String... plugins) {
        getSoftDepends().addAll(plugins);
    }

    /** Adds redstone-database with the SQLite, MySQL and MariaDB drivers. */
    public void database() {
        database("sqlite", "mysql", "mariadb");
    }

    /** Adds redstone-database with only the given drivers. */
    public void database(String... drivers) {
        for (String driver : drivers) {
            if (!List.of("sqlite", "mysql", "mariadb").contains(driver)) {
                throw new IllegalArgumentException("Unknown database driver '" + driver + "': use sqlite, mysql or mariadb");
            }
        }
        getUseDatabase().set(true);
        getDrivers().addAll(drivers);
    }
}
