package io.github.mrjimin.example.greeting;

import io.github.mrjimin.redstone.annotation.Service;
import io.github.mrjimin.redstone.annotation.Value;

@Service
public class GreetingService {
    private final String greeting;

    public GreetingService(@Value("greeting.message:Hello") String greeting) {
        this.greeting = greeting;
    }

    public String greet(String name) {
        return greeting + ", " + name + "!";
    }
}
