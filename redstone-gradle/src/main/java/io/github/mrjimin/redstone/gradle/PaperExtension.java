package io.github.mrjimin.redstone.gradle;

import org.gradle.api.Action;
import org.gradle.api.NamedDomainObjectContainer;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;

/** The {@code paper { }} block: the content of paper-plugin.yml. Every value is optional. */
public abstract class PaperExtension {
    public abstract Property<String> getName();

    public abstract Property<String> getVersion();

    /** Found from {@code @RedstoneApplication} when not set. */
    public abstract Property<String> getMain();

    /** Also selects the paper-api version. */
    public abstract Property<String> getApiVersion();

    public abstract Property<String> getDescription();

    public abstract ListProperty<String> getAuthors();

    public abstract Property<String> getWebsite();

    public abstract Property<String> getPrefix();

    /** {@code STARTUP} or {@code POSTWORLD}. */
    public abstract Property<String> getLoad();

    public abstract ListProperty<String> getProvides();

    /** Only marks the plugin. Redstone itself does not support Folia yet. */
    public abstract Property<Boolean> getFoliaSupported();

    public abstract NamedDomainObjectContainer<PaperDependency> getServerDependencies();

    public abstract NamedDomainObjectContainer<PaperPermission> getPermissions();

    public void serverDependencies(Action<? super NamedDomainObjectContainer<PaperDependency>> action) {
        action.execute(getServerDependencies());
    }

    public void permissions(Action<? super NamedDomainObjectContainer<PaperPermission>> action) {
        action.execute(getPermissions());
    }
}
