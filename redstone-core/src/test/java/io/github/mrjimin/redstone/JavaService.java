package io.github.mrjimin.redstone;

import io.github.mrjimin.redstone.annotation.PostConstruct;
import io.github.mrjimin.redstone.annotation.Service;
import io.github.mrjimin.redstone.annotation.Value;

@Service
public class JavaService {
    private final JavaProperties properties;
    private final String suffix;
    private boolean ready;

    public JavaService(JavaProperties properties, @Value("java.suffix:!") String suffix, @Value("java.size:2") int size) {
        this.properties = properties;
        this.suffix = suffix.repeat(size) + String.join("", properties.names());
    }

    @PostConstruct
    public void init() {
        ready = true;
    }

    public String greet() {
        return ready ? properties.greeting().repeat(properties.times()) + suffix : "";
    }
}
