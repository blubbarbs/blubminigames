package com.gmail.blubberalls.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public abstract class Command {
    private String name;
    private String path;
    private BrigadierCommandWrapper wrapper = null;

    private void assertInitialized() {
        if (wrapper == null)
            throw new RuntimeException("This command has not been initialized");
    }

    void initialize(String path, BrigadierCommandWrapper wrapper) {
        this.wrapper = wrapper;
        this.path = path;
        this.name = Arrays.stream(path.split("\\.")).toList().getFirst();
    }

    public String getName() {
        return name;
    }

    public String getPath() {
        return path;
    }

    public String getDescription() {
        assertInitialized();

        return wrapper.getDescription();
    }

    public int getRequiredArguments() {
        assertInitialized();

        return wrapper.getRequiredArguments();
    }

    public boolean isPlayerOnly() {
        assertInitialized();

        return wrapper.isPlayerOnly();
    }

    public ConfigurationSection getConfigurationSection() {
        assertInitialized();

        return wrapper.getConfigurationSection();
    }

    public abstract void run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    public boolean requires(CommandSourceStack source) {
        return true;
    }
    public List<String> getSuggestions(CommandContext<CommandSourceStack> context, String argument, String partial) {
        return Collections.emptyList();
    };

}
