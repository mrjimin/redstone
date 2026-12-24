package io.github.mrjimin.redstone.gradle;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.TaskAction;

/** Writes paper-plugin.yml and the library list that RedstoneLoader reads. */
public abstract class GeneratePaperPlugin extends DefaultTask {
    private static final String LOADER = "io.github.mrjimin.redstone.paper.loader.RedstoneLoader";
    private static final String ANNOTATION = "Lio/github/mrjimin/redstone/annotation/RedstoneApplication;";

    @Input
    public abstract Property<String> getPluginName();

    @Input
    public abstract Property<String> getPluginVersion();

    @Input
    @Optional
    public abstract Property<String> getMain();

    @Input
    public abstract Property<String> getApiVersion();

    @Input
    @Optional
    public abstract Property<String> getPluginDescription();

    @Input
    public abstract ListProperty<String> getAuthors();

    @Input
    public abstract ListProperty<String> getDepends();

    @Input
    public abstract ListProperty<String> getSoftDepends();

    @Input
    public abstract ListProperty<String> getLibraries();

    /** False when the project has its own paper-plugin.yml. */
    @Input
    public abstract Property<Boolean> getWriteDescriptor();

    @Classpath
    public abstract ConfigurableFileCollection getClassDirectories();

    @OutputDirectory
    public abstract DirectoryProperty getOutputDirectory();

    @TaskAction
    public void generate() throws IOException {
        Path output = getOutputDirectory().get().getAsFile().toPath();
        Files.createDirectories(output);
        Files.write(output.resolve("redstone-libraries.txt"), getLibraries().get());
        Path descriptor = output.resolve("paper-plugin.yml");
        if (getWriteDescriptor().get()) {
            Files.writeString(descriptor, descriptor());
        } else {
            Files.deleteIfExists(descriptor);
        }
    }

    private String descriptor() {
        StringBuilder yml = new StringBuilder();
        line(yml, "name", getPluginName().get());
        line(yml, "version", getPluginVersion().get());
        line(yml, "main", getMain().isPresent() ? getMain().get() : findMain());
        line(yml, "loader", LOADER);
        line(yml, "api-version", getApiVersion().get());
        if (getPluginDescription().isPresent()) line(yml, "description", getPluginDescription().get());
        list(yml, "authors", getAuthors().get());
        dependencies(yml);
        return yml.toString();
    }

    /** A required plugin wins when the same name is also listed as optional. */
    private void dependencies(StringBuilder yml) {
        Map<String, Boolean> plugins = new LinkedHashMap<>();
        getDepends().get().forEach(plugin -> plugins.put(plugin, true));
        getSoftDepends().get().forEach(plugin -> plugins.putIfAbsent(plugin, false));
        if (plugins.isEmpty()) return;
        yml.append("dependencies:\n  server:\n");
        plugins.forEach((plugin, required) -> yml.append("    ").append(quote(plugin)).append(":\n")
                .append("      load: BEFORE\n")
                .append("      required: ").append(required).append('\n')
                .append("      join-classpath: true\n"));
    }

    private static String quote(String value) {
        return "'" + value.replace("'", "''") + "'";
    }

    private static void line(StringBuilder yml, String key, String value) {
        yml.append(key).append(": ").append(quote(value)).append('\n');
    }

    private static void list(StringBuilder yml, String key, List<String> values) {
        if (values.isEmpty()) return;
        yml.append(key).append(":\n");
        values.forEach(value -> yml.append("  - ").append(quote(value)).append('\n'));
    }

    /** Looks for the one compiled class that carries @RedstoneApplication. */
    private String findMain() {
        List<String> found = new ArrayList<>();
        for (File directory : getClassDirectories()) {
            if (!directory.isDirectory()) continue;
            Path root = directory.toPath();
            try (Stream<Path> files = Files.walk(root)) {
                files.filter(file -> file.toString().endsWith(".class")).forEach(file -> {
                    if (contains(file, ANNOTATION)) {
                        String name = root.relativize(file).toString().replace(File.separatorChar, '.');
                        found.add(name.substring(0, name.length() - ".class".length()));
                    }
                });
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        if (found.size() != 1) {
            String problem = found.isEmpty()
                    ? "No class is annotated with @RedstoneApplication"
                    : "More than one @RedstoneApplication class: " + found.stream().sorted().collect(Collectors.joining(", "));
            throw new GradleException(problem + ". Set it with redstone { main = \"...\" }");
        }
        return found.get(0);
    }

    private static boolean contains(Path file, String text) {
        try {
            return new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1).contains(text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
