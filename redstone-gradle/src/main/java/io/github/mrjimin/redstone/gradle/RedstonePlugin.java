package io.github.mrjimin.redstone.gradle;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Callable;
import javax.inject.Inject;
import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.ArtifactView;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.Dependency;
import org.gradle.api.file.ArchiveOperations;
import org.gradle.api.file.DuplicatesStrategy;
import org.gradle.api.file.FileCollection;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.Copy;
import org.gradle.api.tasks.Delete;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.api.tasks.bundling.Jar;
import org.gradle.jvm.toolchain.JavaLanguageVersion;

/** {@code id("io.github.mrjimin.redstone")}: everything a Redstone plugin project needs. */
public abstract class RedstonePlugin implements Plugin<Project> {
    @Inject
    protected abstract ArchiveOperations getArchives();

    @Override
    public void apply(Project project) {
        project.getPluginManager().apply("java");
        project.getPluginManager().apply("org.jetbrains.kotlin.jvm");

        RedstoneExtension redstone = project.getExtensions().create("redstone", RedstoneExtension.class);
        redstone.getPluginName().convention(project.getName());
        redstone.getPaper().convention("26.3");
        redstone.getUseDatabase().convention(false);

        project.getRepositories().mavenCentral();
        project.getRepositories().maven(repository -> repository.setUrl("https://repo.papermc.io/repository/maven-public/"));

        JavaPluginExtension java = project.getExtensions().getByType(JavaPluginExtension.class);
        java.getToolchain().getLanguageVersion().convention(JavaLanguageVersion.of(25));
        project.getTasks().withType(JavaCompile.class).configureEach(task -> task.getOptions().getCompilerArgs().add("-parameters"));

        addDependencies(project, redstone);
        configureJar(project, redstone, java);
    }

    private void addDependencies(Project project, RedstoneExtension redstone) {
        String version = version();
        Configuration implementation = project.getConfigurations().getByName("implementation");
        implementation.getDependencies().addAllLater(dependencies(project, project.provider(() -> {
            List<String> modules = new ArrayList<>(List.of("redstone-paper"));
            if (redstone.getUseDatabase().get()) modules.add("redstone-database");
            return modules.stream().map(module -> Libraries.GROUP + ":" + module + ":" + version).toList();
        })));
        project.getConfigurations().getByName("compileOnly").getDependencies()
                .addAllLater(dependencies(project, redstone.getPaper().map(paper -> List.of("io.papermc.paper:paper-api:" + paper + ".build.+"))));
    }

    private org.gradle.api.provider.Provider<List<Dependency>> dependencies(Project project, org.gradle.api.provider.Provider<List<String>> notations) {
        var list = project.getObjects().listProperty(Dependency.class);
        list.set(notations.map(values -> values.stream().map(project.getDependencies()::create).toList()));
        return list;
    }

    private void configureJar(Project project, RedstoneExtension redstone, JavaPluginExtension java) {
        Configuration runtime = project.getConfigurations().getByName("runtimeClasspath");
        SourceSet main = java.getSourceSets().getByName("main");

        TaskProvider<GeneratePluginYml> generate = project.getTasks().register("generatePluginYml", GeneratePluginYml.class, task -> {
            task.setDescription("Writes plugin.yml from the redstone block and the dependencies");
            task.getPluginName().set(redstone.getPluginName());
            task.getPluginVersion().set(project.provider(() -> String.valueOf(project.getVersion())));
            task.getMain().set(redstone.getMain());
            task.getApiVersion().set(redstone.getPaper());
            task.getPluginDescription().set(redstone.getDescription());
            task.getAuthors().set(redstone.getAuthors());
            task.getDepends().set(redstone.getDepends());
            task.getSoftDepends().set(redstone.getSoftDepends());
            task.getLibraries().set(runtime.getIncoming().getResolutionResult().getRootComponent()
                    .map(root -> Libraries.of(root, redstone.getUseDatabase().get(), redstone.getDrivers().get())));
            task.getClassDirectories().from(main.getOutput().getClassesDirs());
            task.getOutputDirectory().set(project.getLayout().getBuildDirectory().dir("generated/redstone"));
            // A hand-written file always wins.
            boolean handWritten = main.getResources().getSrcDirs().stream()
                    .anyMatch(directory -> new File(directory, "plugin.yml").exists() || new File(directory, "paper-plugin.yml").exists());
            task.onlyIf("there is no hand-written plugin.yml", t -> !handWritten);
        });

        FileCollection bundled = runtime.getIncoming().artifactView((ArtifactView.ViewConfiguration view) ->
                view.componentFilter(Libraries::isBundled)).getFiles();
        ArchiveOperations archives = getArchives();

        TaskProvider<Jar> jar = project.getTasks().named("jar", Jar.class, task -> {
            task.getDestinationDirectory().set(project.getLayout().getProjectDirectory().dir("target"));
            task.getArchiveBaseName().set(redstone.getPluginName());
            task.setDuplicatesStrategy(DuplicatesStrategy.EXCLUDE);
            task.from(generate.map(GeneratePluginYml::getOutputDirectory));
            task.dependsOn(bundled);
            task.from((Callable<List<Object>>) () -> bundled.getFiles().stream()
                    .map(file -> file.isDirectory() ? (Object) file : archives.zipTree(file))
                    .toList());
        });

        project.getTasks().register("deploy", Copy.class, task -> {
            task.setGroup("build");
            task.setDescription("Copies the plugin jar into the server set by redstone { server = \"...\" }");
            task.from(jar);
            var server = redstone.getServer();
            task.into(server.map(path -> new File(path, "plugins")).orElse(new File(project.getProjectDir(), "build/no-server")));
            task.doFirst(t -> {
                if (!server.isPresent()) throw new GradleException("Set the test server folder: redstone { server = \"/path/to/server\" }");
            });
        });

        project.getPluginManager().apply("base");
        project.getTasks().named("clean", Delete.class, task -> task.delete(project.getLayout().getProjectDirectory().dir("target")));
    }

    private static String version() {
        Properties properties = new Properties();
        try (InputStream input = RedstonePlugin.class.getResourceAsStream("/redstone-gradle.properties")) {
            properties.load(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return properties.getProperty("version");
    }
}
