package io.github.mrjimin.redstone.gradle;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Renders the settings of the build. {@code values} is read below application.yml, and {@code template}
 * is the application.yml a server starts with: the same lines, commented out.
 */
final class SettingsYml {
    private final StringBuilder yml = new StringBuilder();
    private final boolean template;

    private SettingsYml(boolean template) {
        this.template = template;
    }

    static String values(RedstoneExtension redstone) {
        return render(redstone, new SettingsYml(false));
    }

    static String template(RedstoneExtension redstone) {
        return render(redstone, new SettingsYml(true));
    }

    private static String render(RedstoneExtension redstone, SettingsYml out) {
        if (out.template) {
            out.raw("# Settings of this plugin. Each line shows the default: remove its # to change it.");
            out.raw("# Restart the server after editing.");
        }
        out.raw("redstone:");
        out.raw("  lang:");
        out.value(2, "default", PaperYml.quote(redstone.getLanguage().get()), "console; players read their language, then English");
        out.value(2, "use-client-locale", redstone.getUseClientLocale().get(), "false: everyone sees the default");
        if (redstone.getUseDatabase().get()) out.database(redstone);
        return out.yml.toString();
    }

    private void database(RedstoneExtension redstone) {
        List<DatabaseType> drivers = redstone.getDrivers().get().stream().distinct().toList();
        DatabaseSettings settings = redstone.getDatabaseSettings();
        boolean sqlite = drivers.contains(DatabaseType.SQLITE);
        boolean server = drivers.stream().anyMatch(type -> type != DatabaseType.SQLITE);

        raw("  database:");
        value(2, "type", drivers.get(0).id(), String.join(", ", drivers.stream().map(DatabaseType::id).toList()));
        if (sqlite) value(2, "file", PaperYml.quote(settings.getFile().get()), "sqlite");
        if (server) {
            value(2, "host", PaperYml.quote(settings.getHost().get()), null);
            // Without a value, the plugin takes the usual one of the type.
            DatabaseType serverType = drivers.stream().filter(type -> type != DatabaseType.SQLITE).findFirst().orElseThrow();
            if (template || settings.getPort().isPresent()) {
                value(2, "port", settings.getPort().getOrElse(serverType.defaultPort), null);
            }
            value(2, "database", PaperYml.quote(settings.getDatabaseName().get()), null);
            if (template || settings.getUsername().isPresent()) {
                value(2, "username", PaperYml.quote(settings.getUsername().getOrElse(serverType.defaultUsername)), null);
            }
            value(2, "password", "''", null);
            value(2, "pool-size", settings.getPoolSize().get(), null);
            // Left out unless set, so that it follows pool-size.
            if (settings.getMinimumIdle().isPresent()) value(2, "minimum-idle", settings.getMinimumIdle().get(), null);
            value(2, "max-lifetime", settings.getMaxLifetime().get(), "seconds");
        }
        value(2, "connection-timeout", settings.getConnectionTimeout().get(), "seconds");
        value(2, "save-interval", settings.getSaveInterval().get(), "seconds between player data saves");
        value(2, "lock-seconds", settings.getLockSeconds().get(), null);

        Map<String, String> properties = new LinkedHashMap<>(settings.getProperties().get());
        if (properties.isEmpty()) return;
        raw("    properties:");
        properties.forEach((key, value) -> value(3, PaperYml.quote(key), PaperYml.quote(value), null));
    }

    private void value(int depth, String key, Object value, String comment) {
        String line = key + ": " + value + (comment == null ? "" : "  # " + comment);
        raw("  ".repeat(depth) + (template ? "# " : "") + line);
    }

    private void raw(String line) {
        yml.append(line).append('\n');
    }
}
