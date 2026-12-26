package io.github.mrjimin.redstone.paper.loader;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Downloads the libraries listed in {@code redstone-libraries.txt}, which the Redstone Gradle plugin writes.
 * Written in Java because Kotlin is not on the classpath yet when this runs.
 */
@SuppressWarnings("UnstableApiUsage")
public final class RedstoneLoader implements PluginLoader {
    private static final String LIBRARIES = "redstone-libraries.txt";

    @Override
    public void classloader(PluginClasspathBuilder builder) {
        MavenLibraryResolver resolver = new MavenLibraryResolver();
        resolver.addRepository(new RemoteRepository.Builder("central", "default", MavenLibraryResolver.MAVEN_CENTRAL_DEFAULT_MIRROR).build());
        for (String library : libraries(builder.getContext().getPluginSource())) {
            resolver.addDependency(new Dependency(new DefaultArtifact(library), null));
        }
        builder.addLibrary(resolver);
    }

    private static List<String> libraries(Path pluginJar) {
        try (JarFile jar = new JarFile(pluginJar.toFile())) {
            JarEntry entry = jar.getJarEntry(LIBRARIES);
            if (entry == null) {
                throw new IllegalStateException(LIBRARIES + " is missing: build the plugin with the Redstone Gradle plugin");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(jar.getInputStream(entry), StandardCharsets.UTF_8))) {
                return reader.lines().map(String::trim).filter(line -> !line.isEmpty()).toList();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
