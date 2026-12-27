package com.gmail.blubberalls.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class CommandLoader {
    private static CommandNode<CommandSourceStack> buildCommand(ConfigurationSection commandSection) {
        String name =  commandSection.getName();
        ArgumentBuilder<CommandSourceStack, ?> builder;

        if (name.startsWith("<") && name.endsWith(">")) {
            name =  name.substring(1, name.length() - 1);
            ArgumentType<?> argType = ArgumentTypes.constructType(commandSection);
            builder = RequiredArgumentBuilder.argument(name, argType);
        }
        else {
            builder = Commands.literal(commandSection.getName());
        }

        BrigadierCommandWrapper wrapper = new BrigadierCommandWrapper(commandSection);

        builder.requires(wrapper);
        if (!wrapper.hasSubcommands() && wrapper.getRequiredArguments() == 0)
            builder.executes(wrapper);

        CommandNode<CommandSourceStack> node = builder.build();

        if (wrapper.hasSubcommands()) {
            ConfigurationSection subcommandsSection = commandSection.getConfigurationSection("subcommands");

            for (String subcommandName : subcommandsSection.getKeys(false)) {
                ConfigurationSection subcommandSection = subcommandsSection.getConfigurationSection(subcommandName);
                node.addChild(buildCommand(subcommandSection));
            }
        }
        else if (commandSection.contains("arguments")) {
            ConfigurationSection argumentsSection = commandSection.getConfigurationSection("arguments");
            CommandNode<CommandSourceStack> currentNode = node;
            int index = 1;

            for (String argumentName : argumentsSection.getKeys(false)) {
                ConfigurationSection argumentSection = argumentsSection.getConfigurationSection(argumentName);
                ArgumentType<?> argType = ArgumentTypes.constructType(argumentSection);
                RequiredArgumentBuilder<CommandSourceStack, ?> argumentBuilder = Commands.argument(argumentSection.getName(), argType);

                argumentBuilder.requires(wrapper);
                if (index >= wrapper.getRequiredArguments())
                    argumentBuilder.executes(wrapper);

                if (argumentSection.getBoolean("suggestion_override", false)) {
                    argumentBuilder.suggests((context, suggestionsBuilder) -> {
                        List<String> suggestions = wrapper.getSuggestions(context, argumentName, suggestionsBuilder.getRemaining());
                        String partialLower = suggestionsBuilder.getRemainingLowerCase();

                        if (suggestions.isEmpty()) {
                            return argType.listSuggestions(context, suggestionsBuilder);
                        }
                        else {
                            suggestions.stream()
                                    .filter(s -> s.toLowerCase(Locale.ROOT).startsWith(partialLower))
                                    .forEach(suggestionsBuilder::suggest);

                            return suggestionsBuilder.buildFuture();
                        }
                    });
                }

                ArgumentCommandNode<CommandSourceStack, ?> argumentNode = argumentBuilder.build();

                currentNode.addChild(argumentNode);
                currentNode = argumentNode;
                index++;
            }
        }

        return node;
    }

    public static void loadCommands(CommandDispatcher<CommandSourceStack> dispatcher, Plugin plugin) {
        Reader reader = new InputStreamReader(Objects.requireNonNull(plugin.getResource("commands.yml")));
        FileConfiguration config = YamlConfiguration.loadConfiguration(reader);
        ConfigurationSection commandsSection = config.getRoot();

        for (String commandName : commandsSection.getKeys(false)) {
            ConfigurationSection section = commandsSection.getConfigurationSection(commandName);

            if (section == null)
                continue;

            CommandNode<CommandSourceStack> node = buildCommand(section);

            dispatcher.getRoot().addChild(node);
        }
    }

    public static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher, Plugin plugin, String commandPath, Command command) {
        CommandNode<CommandSourceStack> node = dispatcher.findNode(List.of(commandPath.split("\\.")));

        if (node == null)
            throw new RuntimeException("Command + " + commandPath + " not found!");

        if (!(node.getRequirement() instanceof BrigadierCommandWrapper wrapper))
            throw new RuntimeException("Command " +  commandPath + " is not a valid executable command");

        wrapper.setCommand(commandPath, command);
    }

}
