package io.github.mrjimin.redstone.gradle;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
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

/** Writes paper-plugin.yml, the settings of the build and the library list that RedstoneLoader reads. */
public abstract class GeneratePaperPlugin extends DefaultTask {
    private static final String ANNOTATION = "Lio/github/mrjimin/redstone/annotation/RedstoneApplication;";

    /** paper-plugin.yml without the main line. */
    @Input
    public abstract Property<String> getDescriptor();

    /** Read by Redstone below application.yml. */
    @Input
    public abstract Property<String> getSettings();

    /** The application.yml of a server, when the project has none. */
    @Input
    public abstract Property<String> getSettingsTemplate();

    @Input
    @Optional
    public abstract Property<String> getMain();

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
        Files.writeString(output.resolve("redstone-settings.yml"), getSettings().get());
        Files.writeString(output.resolve("redstone-application.yml"), getSettingsTemplate().get());
        Path descriptor = output.resolve("paper-plugin.yml");
        if (getWriteDescriptor().get()) {
            String main = getMain().isPresent() ? getMain().get() : findMain();
            Files.writeString(descriptor, "main: " + PaperYml.quote(main) + "\n" + getDescriptor().get());
        } else {
            Files.deleteIfExists(descriptor);
        }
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
