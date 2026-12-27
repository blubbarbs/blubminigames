package com.gmail.blubberalls.command;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

public class BrigadierCommandWrapper implements com.mojang.brigadier.Command<CommandSourceStack>, Predicate<CommandSourceStack> {
    public static SimpleCommandExceptionType ERROR_UNIMPLEMENTED = new SimpleCommandExceptionType(new LiteralMessage("This command has not been implemented"));
    public static SimpleCommandExceptionType ERROR_PLAYER_ONLY = new SimpleCommandExceptionType(new LiteralMessage("This command may only be run by players"));

    private Command command = null;
    private String description = "";
    private boolean hasSubcommands = false;
    private boolean playerOnly = true;
    private int requiredArguments = 0;
    private ConfigurationSection configurationSection;

    public BrigadierCommandWrapper(ConfigurationSection section) {
        configurationSection = section;
        hasSubcommands = section.contains("subcommands");
        playerOnly = section.getBoolean("player-only", true);
        description = section.getString("description");

        if (section.contains("subcommands") && section.contains("arguments"))
            throw new IllegalStateException("Cannot have both subcommands and arguments in the same command for " + section.getCurrentPath());

        if (section.contains("arguments")) {
            ConfigurationSection argumentsSection = section.getConfigurationSection("arguments");
            boolean requiredIntegrityCheck = true;

            for (String argument : argumentsSection.getKeys(false)) {
                ConfigurationSection argumentSection = argumentsSection.getConfigurationSection(argument);
                boolean required = argumentSection.getBoolean("required", true);

                if (!requiredIntegrityCheck && required)
                    throw new IllegalStateException("Cannot have a required argument following a non required argument");

                if (argumentSection.getBoolean("required", true))
                    requiredArguments++;
                else
                    requiredIntegrityCheck = false;
            }
        }
    }

    public ConfigurationSection getConfigurationSection() {
        return configurationSection;
    }

    public String getDescription() {
        return description;
    }

    public int getRequiredArguments() {
        return requiredArguments;
    }

    public boolean hasSubcommands() {
        return hasSubcommands;
    }

    public boolean isPlayerOnly() {
        return playerOnly;
    }

    public void setCommand(String path, Command command) {
        this.command = command;
        command.initialize(path, this);
    }

    public boolean test(CommandSourceStack context) {
        if (playerOnly && !(context.getExecutor() instanceof Player))
            return false;

        String permission = configurationSection.getString("permission");

        if (permission != null && context.getExecutor() instanceof Player player && !player.hasPermission(permission))
            return false;

        if (command == null)
            return true;

        return command.requires(context);
    }

    public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (command == null)
            throw ERROR_UNIMPLEMENTED.create();

        command.run(context);
        return com.mojang.brigadier.Command.SINGLE_SUCCESS;
    }

    public List<String> getSuggestions(CommandContext<CommandSourceStack> context, String argument, String partial) {
        if (this.command == null)
            return Collections.emptyList();

        return this.command.getSuggestions(context, argument, partial);
    }
}
