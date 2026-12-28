package com.gmail.blubberalls.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.*;

public class CommandLoader {
    private static HashMap<Plugin, List<Command>> COMMAND_ROOTS = new HashMap<>();
    private static HashMap<Plugin, HashMap<String, Command>> COMMAND_TAGS = new HashMap<>();

    private static void loadCommands(Plugin plugin) {
        if (!COMMAND_ROOTS.containsKey(plugin)) {
            COMMAND_ROOTS.put(plugin, new ArrayList<>());
            COMMAND_TAGS.put(plugin, new HashMap<>());
        }
        else {
            COMMAND_ROOTS.get(plugin).clear();
            COMMAND_TAGS.get(plugin).clear();
        }

        List<Command> commands = COMMAND_ROOTS.get(plugin);
        HashMap<String, Command> commandTags = COMMAND_TAGS.get(plugin);
        Reader reader = new InputStreamReader(Objects.requireNonNull(plugin.getResource("commands.yml")));
        FileConfiguration config = YamlConfiguration.loadConfiguration(reader);
        ConfigurationSection commandsSection = config.getRoot();

        for (String commandName : commandsSection.getKeys(false)) {
            ConfigurationSection section = commandsSection.getConfigurationSection(commandName);

            if (section == null)
                continue;

            Command command = new Command(section);

            if (!command.isLiteral())
                throw new RuntimeException("Cannot have a non literal node as a root");

            if (command.getTag() != null)
                commandTags.put(command.getTag(), command);

            commands.add(command);
        }
    }

    public static Command getCommand(Plugin plugin, String commandPath) {
        if (!COMMAND_ROOTS.containsKey(plugin))
            loadCommands(plugin);

        Queue<String> pathQueue = new LinkedList<>(Arrays.asList(commandPath.split("\\.")));

        Command command = null;
        String rootName = pathQueue.poll();

        for (Command com : COMMAND_ROOTS.get(plugin)) {
            if (com.getName().equals(rootName)) {
                command = com.getChild(pathQueue);
                break;
            }
        }

        if (command == null && COMMAND_TAGS.get(plugin).containsKey(rootName)) {
            command = COMMAND_TAGS.get(plugin).get(rootName);
        }

        return command;
    }

    public static void buildCommands(CommandDispatcher<CommandSourceStack> dispatcher, Plugin plugin) {
        if (!COMMAND_ROOTS.containsKey(plugin))
            loadCommands(plugin);

        for (Command command : COMMAND_ROOTS.get(plugin)) {
            command.build();
            dispatcher.getRoot().addChild(command.getBrigadierNode());
        }
    }

}
