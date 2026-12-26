package io.github.mrjimin.redstone.gradle;

import org.gradle.api.Named;
import org.gradle.api.provider.Property;

import javax.inject.Inject;

/** A plugin under {@code dependencies.server}. */
public abstract class PaperDependency implements Named {
    private final String name;

    @Inject
    public PaperDependency(String name) {
        this.name = name;
        getRequired().convention(true);
        getLoad().convention("BEFORE");
        getJoinClasspath().convention(true);
    }

    @Override
    public String getName() {
        return name;
    }

    public abstract Property<Boolean> getRequired();

    /** {@code BEFORE}: that plugin loads first. Also {@code AFTER} or {@code OMIT}. */
    public abstract Property<String> getLoad();

    public abstract Property<Boolean> getJoinClasspath();
}
