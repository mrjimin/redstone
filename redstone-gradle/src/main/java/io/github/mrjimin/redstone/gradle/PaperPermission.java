package io.github.mrjimin.redstone.gradle;

import javax.inject.Inject;
import org.gradle.api.Named;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;

public abstract class PaperPermission implements Named {
    private final String name;

    @Inject
    public PaperPermission(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    public abstract Property<String> getDescription();

    /** {@code true}, {@code false}, {@code op} or {@code not op}. */
    public abstract Property<String> getDefault();

    public abstract MapProperty<String, Boolean> getChildren();
}
