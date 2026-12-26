package io.github.mrjimin.redstone.gradle;

import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.ArtifactView;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.Dependency;
import org.gradle.api.file.ArchiveOperations;
import org.gradle.api.file.DuplicatesStrategy;
import org.gradle.api.file.FileCollection;
import org.gradle.api.logging.Logger;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.Copy;
import org.gradle.api.tasks.Delete;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.api.tasks.bundling.Jar;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.api.tasks.testing.Test;
import org.gradle.api.tasks.testing.logging.TestExceptionFormat;
import org.gradle.api.tasks.testing.logging.TestLogEvent;
import org.gradle.jvm.toolchain.JavaLanguageVersion;

import javax.inject.Inject;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;

/** {@code id("io.github.mrjimin.redstone")}: everything a Redstone plugin project needs. */
public abstract class RedstonePlugin implements Plugin<Project> {
    private static final String JUNIT = "6.1.3";

    @Inject
    protected abstract ArchiveOperations getArchives();

    @Override
    public void apply(Project project) {
        project.getPluginManager().apply("java");
        project.getPluginManager().apply("org.jetbrains.kotlin.jvm");
        openApplicationClass(project);

        RedstoneExtension redstone = project.getExtensions().create("redstone", RedstoneExtension.class);
        redstone.getUseDatabase().convention(false);
        redstone.getUseTest().convention(false);
        redstone.getUseNms().convention(false);
        redstone.getName().convention(project.getName());
        redstone.getVersion().convention(project.provider(() -> String.valueOf(project.getVersion())));
        redstone.getApiVersion().convention("26.3");
        redstone.getFoliaSupported().convention(false);
        conventions(redstone);

        project.getRepositories().mavenCentral();
        project.getRepositories().maven(repository -> repository.setUrl("https://repo.papermc.io/repository/maven-public/"));

        JavaPluginExtension java = project.getExtensions().getByType(JavaPluginExtension.class);
        java.getToolchain().getLanguageVersion().convention(JavaLanguageVersion.of(25));
        project.getTasks().withType(JavaCompile.class).configureEach(task -> task.getOptions().getCompilerArgs().add("-parameters"));

        addDependencies(project, redstone);
        configureJar(project, redstone, java);
        addTestDependencies(project, redstone);
        project.afterEvaluate(ignored -> {
            if (redstone.getUseTest().get()) testAgainstJar(project, java);
        });
    }

    /** A test loads a subclass of the plugin class, which Kotlin would otherwise make final. */
    private static void openApplicationClass(Project project) {
        project.getPluginManager().apply("org.jetbrains.kotlin.plugin.allopen");
        Object allOpen = project.getExtensions().getByName("allOpen");
        try {
            allOpen.getClass().getMethod("annotation", String.class)
                    .invoke(allOpen, "io.github.mrjimin.redstone.annotation.RedstoneApplication");
        } catch (ReflectiveOperationException e) {
            throw new GradleException("Could not configure the all-open compiler plugin", e);
        }
    }

    private void addTestDependencies(Project project, RedstoneExtension redstone) {
        String version = version();
        org.gradle.api.provider.Provider<List<String>> notations = project.provider(() -> {
            List<String> result = new ArrayList<>();
            if (!redstone.getUseTest().get()) return result;
            result.add(Libraries.GROUP + ":redstone-test:" + version);
            result.add("io.papermc.paper:paper-api:" + redstone.getApiVersion().get() + ".build.+");
            result.add("org.jetbrains.kotlin:kotlin-test-junit5:" + Libraries.KOTLIN);
            result.add("org.junit.jupiter:junit-jupiter:" + JUNIT);
            // What the server would download. Tests use SQLite.
            Libraries.defaults(redstone.getUseDatabase().get(), List.of("sqlite"))
                    .forEach((module, libraryVersion) -> result.add(module + ":" + libraryVersion));
            return result;
        });
        project.getConfigurations().getByName("testImplementation").getDependencies()
                .addAllLater(dependencies(project, notations));
        project.getConfigurations().getByName("testRuntimeOnly").getDependencies()
                .addAllLater(dependencies(project, project.provider(() -> redstone.getUseTest().get()
                        ? List.of("org.junit.platform:junit-platform-launcher:" + JUNIT) : List.<String>of())));
    }

    /** Redstone reads files of the plugin jar, so the tests run against it instead of the class folders. */
    private static void testAgainstJar(Project project, JavaPluginExtension java) {
        SourceSet main = java.getSourceSets().getByName("main");
        TaskProvider<Jar> jar = project.getTasks().named("jar", Jar.class);
        project.getTasks().named("test", Test.class, test -> {
            test.useJUnitPlatform();
            // A skipped test still builds successfully, so show each result.
            test.getTestLogging().events(TestLogEvent.PASSED, TestLogEvent.SKIPPED, TestLogEvent.FAILED);
            test.getTestLogging().setExceptionFormat(TestExceptionFormat.FULL);
            test.dependsOn(jar);
            test.setClasspath(project.files(jar.flatMap(Jar::getArchiveFile))
                    .plus(test.getClasspath().minus(main.getOutput())));
        });
    }

    private static void conventions(RedstoneExtension redstone) {
        redstone.getLanguage().convention("en_us");
        redstone.getUseClientLocale().convention(true);
        DatabaseSettings database = redstone.getDatabaseSettings();
        database.getFile().convention("data.db");
        database.getHost().convention("localhost");
        database.getPort().convention(3306);
        database.getDatabaseName().convention("minecraft");
        database.getUsername().convention("root");
        database.getPoolSize().convention(10);
        database.getConnectionTimeout().convention(30);
        database.getMaxLifetime().convention(1800);
        database.getSaveInterval().convention(300);
        database.getLockSeconds().convention(30);
    }

    private void addDependencies(Project project, RedstoneExtension redstone) {
        String version = version();
        Configuration implementation = project.getConfigurations().getByName("implementation");
        implementation.getDependencies().addAllLater(dependencies(project, project.provider(() -> {
            List<String> modules = new ArrayList<>(List.of("redstone-paper"));
            if (redstone.getUseDatabase().get()) modules.add("redstone-database");
            if (redstone.getUseNms().get()) {
                modules.add("redstone-nms");
                modules.add("redstone-nms-v26_3");
            }
            return modules.stream().map(module -> Libraries.GROUP + ":" + module + ":" + version).toList();
        })));
        project.getConfigurations().getByName("compileOnly").getDependencies()
                .addAllLater(dependencies(project, redstone.getApiVersion().map(api -> List.of("io.papermc.paper:paper-api:" + api + ".build.+"))));
    }

    private org.gradle.api.provider.Provider<List<Dependency>> dependencies(Project project, org.gradle.api.provider.Provider<List<String>> notations) {
        var list = project.getObjects().listProperty(Dependency.class);
        list.set(notations.map(values -> values.stream().map(project.getDependencies()::create).toList()));
        return list;
    }

    private void configureJar(Project project, RedstoneExtension redstone, JavaPluginExtension java) {
        Configuration runtime = project.getConfigurations().getByName("runtimeClasspath");
        SourceSet main = java.getSourceSets().getByName("main");

        TaskProvider<GeneratePaperPlugin> generate = project.getTasks().register("generatePaperPlugin", GeneratePaperPlugin.class, task -> {
            task.setDescription("Writes paper-plugin.yml from the redstone block and the dependencies");
            task.getDescriptor().set(project.provider(() -> PaperYml.render(redstone)));
            task.getMain().set(redstone.getMain());
            task.getLibraries().set(runtime.getIncoming().getResolutionResult().getRootComponent()
                    .map(root -> Libraries.of(root, redstone.getUseDatabase().get(),
                            redstone.getDrivers().get().stream().map(DatabaseType::id).toList())));
            task.getSettings().set(project.provider(() -> SettingsYml.values(redstone)));
            task.getSettingsTemplate().set(project.provider(() -> SettingsYml.template(redstone)));
            task.getClassDirectories().from(main.getOutput().getClassesDirs());
            task.getOutputDirectory().set(project.getLayout().getBuildDirectory().dir("generated/redstone"));
            // A hand-written file always wins.
            task.getWriteDescriptor().set(main.getResources().getSrcDirs().stream()
                    .noneMatch(directory -> new File(directory, "paper-plugin.yml").exists()));
        });

        FileCollection bundled = runtime.getIncoming().artifactView((ArtifactView.ViewConfiguration view) ->
                view.componentFilter(Libraries::isBundled)).getFiles();
        ArchiveOperations archives = getArchives();

        TaskProvider<Jar> jar = project.getTasks().named("jar", Jar.class, task -> {
            task.getDestinationDirectory().set(project.getLayout().getProjectDirectory().dir("target"));
            task.getArchiveBaseName().set(redstone.getName());
            task.getArchiveVersion().set(redstone.getVersion().map(version -> version.equals("unspecified") ? null : version));
            task.setDuplicatesStrategy(DuplicatesStrategy.EXCLUDE);
            task.from(generate.map(GeneratePaperPlugin::getOutputDirectory));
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
            var name = redstone.getName();
            var jarName = jar.flatMap(Jar::getArchiveFileName);
            task.doFirst(t -> {
                if (!server.isPresent()) throw new GradleException("Set the test server folder: redstone { server = \"/path/to/server\" }");
                removeOldVersions(t.getLogger(), new File(server.get(), "plugins"), name.get(), jarName.get());
            });
        });

        project.getPluginManager().apply("base");
        project.getTasks().named("clean", Delete.class, task -> task.delete(project.getLayout().getProjectDirectory().dir("target")));
    }

    /** Two versions of one plugin in a server stop it from loading either properly. */
    private static void removeOldVersions(Logger logger, File plugins, String name, String current) {
        Pattern versions = Pattern.compile(Pattern.quote(name) + "(-\\d+(\\.\\d+)+(-[A-Za-z0-9.]+)?)?\\.jar");
        File[] old = plugins.listFiles(file -> file.isFile() && !file.getName().equals(current)
                && versions.matcher(file.getName()).matches());
        if (old == null) return;
        for (File file : old) {
            if (file.delete()) logger.lifecycle("Removed the old jar {}", file.getName());
            else logger.warn("Could not remove the old jar {}", file.getName());
        }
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
