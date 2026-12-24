package io.github.mrjimin.example.greeting;

import io.github.mrjimin.redstone.paper.annotation.Command;
import io.github.mrjimin.redstone.paper.annotation.Execute;
import org.bukkit.command.CommandSender;

@Command("greet")
public class GreetingCommand {
    private final GreetingService greetings;

    public GreetingCommand(GreetingService greetings) {
        this.greetings = greetings;
    }

    @Execute
    public void greet(CommandSender sender) {
        sender.sendMessage(greetings.greet(sender.getName()));
    }
}
