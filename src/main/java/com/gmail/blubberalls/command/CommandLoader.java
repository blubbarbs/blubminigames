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
import java.util.*;

public class CommandLoader {
    private static HashMap<Plugin, List<CommandBuilderNode>> COMMAND_ROOTS = new HashMap<>();

    private static void loadCommands(CommandDispatcher<CommandSourceStack> dispatcher, Plugin plugin) {
        if (!COMMAND_ROOTS.containsKey(plugin))
            COMMAND_ROOTS.put(plugin, new ArrayList<>());
        else
            COMMAND_ROOTS.get(plugin).clear();

        List<CommandBuilderNode> commands = COMMAND_ROOTS.get(plugin);
        Reader reader = new InputStreamReader(Objects.requireNonNull(plugin.getResource("commands.yml")));
        FileConfiguration config = YamlConfiguration.loadConfiguration(reader);
        ConfigurationSection commandsSection = config.getRoot();

        for (String commandName : commandsSection.getKeys(false)) {
            ConfigurationSection section = commandsSection.getConfigurationSection(commandName);

            if (section == null)
                continue;

            CommandBuilderNode node = new CommandBuilderNode(section);

            if (!node.isLiteral)
                throw new RuntimeException("Cannot have a non literal node as a root");

            commands.add(node);
        }
    }

    public static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher, Plugin plugin, String commandPath, Command command) {
        if (!COMMAND_ROOTS.containsKey(plugin))
            loadCommands(dispatcher, plugin);

        Queue<String> pathQueue = new LinkedList<>();
        for (String pathComponent : commandPath.split("\\.")) {
            pathQueue.add(pathComponent);
        }

        CommandBuilderNode foundRoot = null;
        String rootName = pathQueue.poll();

        for (CommandBuilderNode node : COMMAND_ROOTS.get(plugin)) {
            if (node.name.equalsIgnoreCase(rootName)) {
                foundRoot = node;
            }
        }

        if (foundRoot == null)
            throw new RuntimeException("Could not find root command" + rootName);

        CommandBuilderNode targetNode = foundRoot.getChild(pathQueue);

        if (targetNode == null)
            throw new RuntimeException("Could not find command " + commandPath);

        targetNode.setCommand(command);
    }

    public static void buildCommands(CommandDispatcher<CommandSourceStack> dispatcher, Plugin plugin) {
        if (!COMMAND_ROOTS.containsKey(plugin))
            return;

        for (CommandBuilderNode node : COMMAND_ROOTS.get(plugin)) {
            CommandNode<CommandSourceStack> built = node.build();
            dispatcher.getRoot().addChild(built);
        }
    }

}
