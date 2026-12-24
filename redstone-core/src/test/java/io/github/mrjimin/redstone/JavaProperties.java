package io.github.mrjimin.redstone;

import io.github.mrjimin.redstone.annotation.ConfigurationProperties;

@ConfigurationProperties(prefix = "java")
public record JavaProperties(String greeting, int times, java.util.List<String> names) {
}
