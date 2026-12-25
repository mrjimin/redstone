package io.github.mrjimin.redstone.gradle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.gradle.api.artifacts.component.ComponentIdentifier;
import org.gradle.api.artifacts.component.ModuleComponentIdentifier;
import org.gradle.api.artifacts.component.ProjectComponentIdentifier;
import org.gradle.api.artifacts.result.DependencyResult;
import org.gradle.api.artifacts.result.ResolvedComponentResult;
import org.gradle.api.artifacts.result.ResolvedDependencyResult;

/** Decides what goes into the jar and what the server downloads. */
final class Libraries {
    static final String GROUP = "io.github.mrjimin";

    static final String KOTLIN = "2.4.21";

    private Libraries() {}

    /** Redstone modules and the project's own modules are packed into the jar. */
    static boolean isBundled(ComponentIdentifier id) {
        return id instanceof ProjectComponentIdentifier
                || id instanceof ModuleComponentIdentifier module && module.getGroup().equals(GROUP);
    }

    /** The libraries the server downloads. A version chosen by the build wins over the default. */
    static List<String> of(ResolvedComponentResult root, boolean database, List<String> drivers) {
        Map<String, String> libraries = defaults(database, drivers);
        walk(root, new HashSet<>(), libraries);
        List<String> result = new ArrayList<>();
        libraries.forEach((module, version) -> result.add(module + ":" + version));
        return result;
    }

    /** The libraries every server downloads, by module. */
    static Map<String, String> defaults(boolean database, List<String> drivers) {
        Map<String, String> libraries = new LinkedHashMap<>();
        add(libraries, "org.jetbrains.kotlin:kotlin-stdlib", KOTLIN);
        add(libraries, "org.jetbrains.kotlin:kotlin-reflect", KOTLIN);
        add(libraries, "org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm", "1.11.0");
        if (database) {
            for (String module : List.of("core", "jdbc", "dao")) {
                add(libraries, "org.jetbrains.exposed:exposed-" + module, "1.6.1");
            }
            add(libraries, "com.zaxxer:HikariCP", "7.1.0");
            if (drivers.contains("sqlite")) add(libraries, "org.xerial:sqlite-jdbc", "3.53.2.0");
            if (drivers.contains("mysql")) add(libraries, "com.mysql:mysql-connector-j", "9.7.0");
            if (drivers.contains("mariadb")) add(libraries, "org.mariadb.jdbc:mariadb-java-client", "3.5.11");
        }
        return libraries;
    }

    private static void add(Map<String, String> libraries, String module, String version) {
        libraries.put(module, version);
    }

    private static void walk(ResolvedComponentResult component, Set<ComponentIdentifier> seen, Map<String, String> libraries) {
        if (!seen.add(component.getId())) return;
        for (DependencyResult dependency : component.getDependencies()) {
            if (dependency.isConstraint() || !(dependency instanceof ResolvedDependencyResult resolved)) continue;
            ResolvedComponentResult selected = resolved.getSelected();
            if (isBundled(selected.getId())) {
                walk(selected, seen, libraries);
            } else if (selected.getId() instanceof ModuleComponentIdentifier module
                    && !resolved.getResolvedVariant().getDisplayName().toLowerCase().contains("platform")) {
                // The server resolves this library's own dependencies.
                libraries.put(module.getGroup() + ":" + module.getModule(), module.getVersion());
            }
        }
    }
}
