package io.github.mrjimin.redstone.gradle;

import org.gradle.api.GradleException;

import java.util.List;

/** Renders everything of paper-plugin.yml except {@code main}. */
final class PaperYml {
    static final String LOADER = "io.github.mrjimin.redstone.paper.loader.RedstoneLoader";

    private final StringBuilder yml = new StringBuilder();

    private PaperYml() {}

    static String render(RedstoneExtension paper) {
        PaperYml out = new PaperYml();
        out.line(0, "name", paper.getName().get());
        out.line(0, "version", paper.getVersion().get());
        out.line(0, "loader", LOADER);
        out.line(0, "api-version", paper.getApiVersion().get());
        if (paper.getDescription().isPresent()) out.line(0, "description", paper.getDescription().get());
        out.list("authors", paper.getAuthors().get());
        if (paper.getWebsite().isPresent()) out.line(0, "website", paper.getWebsite().get());
        if (paper.getPrefix().isPresent()) out.line(0, "prefix", paper.getPrefix().get());
        if (paper.getLoad().isPresent()) out.line(0, "load", oneOf("load", paper.getLoad().get(), "STARTUP", "POSTWORLD"));
        out.list("provides", paper.getProvides().get());
        if (paper.getFoliaSupported().get()) out.raw(0, "folia-supported: true");
        out.dependencies(paper);
        out.permissions(paper);
        return out.yml.toString();
    }

    private void dependencies(RedstoneExtension paper) {
        raw(0, "dependencies:");
        raw(1, "server:");
        for (PaperDependency plugin : paper.getServerDependencies()) {
            raw(2, quote(plugin.getName()) + ":");
            raw(3, "load: " + oneOf("load of " + plugin.getName(), plugin.getLoad().get(), "BEFORE", "AFTER", "OMIT"));
            raw(3, "required: " + plugin.getRequired().get());
            raw(3, "join-classpath: " + plugin.getJoinClasspath().get());
        }
        // For @Placeholder: the expansion has to see the classes of PlaceholderAPI.
        if (paper.getServerDependencies().stream().noneMatch(plugin -> plugin.getName().equals("PlaceholderAPI"))) {
            raw(2, quote("PlaceholderAPI") + ":");
            raw(3, "load: BEFORE");
            raw(3, "required: false");
            raw(3, "join-classpath: true");
        }
    }

    private void permissions(RedstoneExtension paper) {
        if (paper.getPermissions().isEmpty()) return;
        raw(0, "permissions:");
        for (PaperPermission permission : paper.getPermissions()) {
            boolean empty = !permission.getDescription().isPresent() && !permission.getDefault().isPresent()
                    && permission.getChildren().get().isEmpty();
            raw(1, quote(permission.getName()) + (empty ? ": {}" : ":"));
            if (permission.getDescription().isPresent()) line(2, "description", permission.getDescription().get());
            if (permission.getDefault().isPresent()) {
                line(2, "default", oneOf("default of " + permission.getName(), permission.getDefault().get(), "true", "false", "op", "not op"));
            }
            if (!permission.getChildren().get().isEmpty()) {
                raw(2, "children:");
                permission.getChildren().get().forEach((child, value) -> raw(3, quote(child) + ": " + value));
            }
        }
    }

    private static String oneOf(String what, String value, String... allowed) {
        if (!List.of(allowed).contains(value)) {
            throw new GradleException("redstone { }: " + what + " is '" + value + "', use one of " + String.join(", ", allowed));
        }
        return value;
    }

    static String quote(String value) {
        return "'" + value.replace("'", "''") + "'";
    }

    private void raw(int depth, String text) {
        yml.append("  ".repeat(depth)).append(text).append('\n');
    }

    private void line(int depth, String key, String value) {
        raw(depth, key + ": " + quote(value));
    }

    private void list(String key, List<String> values) {
        if (values.isEmpty()) return;
        raw(0, key + ":");
        values.forEach(value -> raw(1, "- " + quote(value)));
    }
}
