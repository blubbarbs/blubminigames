package com.gmail.blubberalls.command;

import com.gmail.blubberalls.command.customargtypes.ChoiceStringArgumentType;
import com.gmail.blubberalls.command.customargtypes.SuggestedStringArgumentType;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.*;
import com.mojang.brigadier.tree.CommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.*;
import java.util.function.Function;

public class CommandLoader {
    public interface ArgTypeFactory extends Function<ConfigurationSection, com.mojang.brigadier.arguments.ArgumentType<?>> {}

    private static HashMap<Plugin, List<Command>> COMMAND_ROOTS = new HashMap<>();
    private static HashMap<Plugin, HashMap<String, Command>> COMMAND_TAGS = new HashMap<>();
    private static final HashMap<String, ArgTypeFactory> DEFAULT_ARGUMENT_TYPES = new HashMap<>();
    private static final HashMap<Plugin, HashMap<String, ArgTypeFactory>> ARGUMENT_TYPES = new HashMap<>();

    private static void registerDefaultType(String name, com.mojang.brigadier.arguments.ArgumentType<?> type) {
        DEFAULT_ARGUMENT_TYPES.put(name, _ -> type);
    }

    private static void registerDefaultType(String name, ArgTypeFactory factory) {
        DEFAULT_ARGUMENT_TYPES.put(name, factory);
    }

    static {
        registerDefaultType(null, StringArgumentType.word());
        registerDefaultType("string", (ConfigurationSection section) -> {
            if (section.contains("suggestions")) {
                List<String> suggestions = section.getStringList("suggestions");
                return new SuggestedStringArgumentType(suggestions);
            }
            else {
                return StringArgumentType.word();
            }
        });
        registerDefaultType("choices", (ConfigurationSection section) -> {
            if (section.contains("choices")) {
                List<String> choices = section.getStringList("choices");
                return new ChoiceStringArgumentType(choices);
            }
            else {
                return StringArgumentType.word();
            }
        });
        registerDefaultType("greedy_string", StringArgumentType.greedyString());
        registerDefaultType("quoted_string", StringArgumentType.string());
        registerDefaultType("bool", BoolArgumentType.bool());
        registerDefaultType("int", (ConfigurationSection section) ->
                IntegerArgumentType.integer(
                        section.getInt("min", Integer.MIN_VALUE),
                        section.getInt("max", Integer.MAX_VALUE)
                )
        );
        registerDefaultType("int_range", ArgumentTypes.integerRange());
        registerDefaultType("long", (ConfigurationSection section) ->
                LongArgumentType.longArg(
                        section.getLong("min", Long.MIN_VALUE),
                        section.getLong("max", Long.MAX_VALUE)
                )
        );
        registerDefaultType("float", (ConfigurationSection section) ->
                FloatArgumentType.floatArg(
                        (float) section.getDouble("min", -Float.MAX_VALUE),
                        (float) section.getDouble("max", Float.MAX_VALUE)
                )
        );
        registerDefaultType("double", (ConfigurationSection section) ->
                DoubleArgumentType.doubleArg(
                        section.getDouble("min", -Double.MAX_VALUE),
                        section.getDouble("max", Double.MAX_VALUE)
                )
        );
        registerDefaultType("double_range", ArgumentTypes.doubleRange());
        registerDefaultType("time", (ConfigurationSection section) -> {
            return section.contains("min") ? ArgumentTypes.time(section.getInt("min")) : ArgumentTypes.time();
        });
        registerDefaultType("player", ArgumentTypes.player());
        registerDefaultType("players", ArgumentTypes.players());
        registerDefaultType("player_profiles", ArgumentTypes.playerProfiles());
        registerDefaultType("entity", ArgumentTypes.entity());
        registerDefaultType("entities", ArgumentTypes.entities());
        registerDefaultType("location", ArgumentTypes.finePosition());
        registerDefaultType("block", ArgumentTypes.blockPosition());
        registerDefaultType("itemstack",  ArgumentTypes.itemStack());
        registerDefaultType("item_predicate", ArgumentTypes.itemPredicate());
        registerDefaultType("blockstate", ArgumentTypes.blockState());
        registerDefaultType("block_predicate", ArgumentTypes.blockInWorldPredicate());
        registerDefaultType("component", ArgumentTypes.component());
    }

    private static void reloadPlugin(Plugin plugin) {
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

            Command command = new Command(null, plugin, section);

            if (!command.isLiteral())
                throw new RuntimeException("Cannot have a non literal node as a root");

            commands.add(command);

            command.forEach(search -> {
                if (search.getTag() != null) {
                    commandTags.put(search.getTag(), search);
                }
            });
        }

    }

    public static Command getCommand(Plugin plugin, String commandPath) {
        if (!COMMAND_ROOTS.containsKey(plugin))
            reloadPlugin(plugin);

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
            reloadPlugin(plugin);

        for (Command command : COMMAND_ROOTS.get(plugin)) {
            command.build();
            dispatcher.getRoot().addChild(command.getBrigadierNode());

            for (CommandAlias alias : command.getAliasCommands()) {
                dispatcher.getRoot().addChild(alias.getBrigadierNode());
            }
        }
    }

    public static void registerArgumentType(Plugin plugin, String name, ArgTypeFactory factory) {
        if (!ARGUMENT_TYPES.containsKey(plugin))
            ARGUMENT_TYPES.put(plugin, new HashMap<>());

        ARGUMENT_TYPES.get(plugin).put(name, factory);
    }

    public static void registerArgumentType(Plugin plugin, String name, com.mojang.brigadier.arguments.ArgumentType<?> type) {
        if (!ARGUMENT_TYPES.containsKey(plugin))
            ARGUMENT_TYPES.put(plugin, new HashMap<>());

        ARGUMENT_TYPES.get(plugin).put(name, section -> type);
    }

    static com.mojang.brigadier.arguments.ArgumentType<?> constructArgumentType(Command command) {
        if (command.isLiteral())
            return null;

        ConfigurationSection section = command.getConfigurationSection();
        String type = section.getString("type", "string");
        HashMap<String, ArgTypeFactory> pluginTypes = ARGUMENT_TYPES.getOrDefault(command.getPlugin(), DEFAULT_ARGUMENT_TYPES);
        ArgTypeFactory factory = pluginTypes.containsKey(type) ? pluginTypes.get(type) : DEFAULT_ARGUMENT_TYPES.get(type);

        if (factory == null)
            throw new RuntimeException("Cannot find argument type for " + type);

        return factory.apply(section);
    }

    static Command getCommandFromBrigadier(CommandNode<?> brigadierNode) {
        if (!(brigadierNode.getRequirement() instanceof Command.RequirementWrapper wrapper))
            return null;

        return wrapper.getCommand();
    }
}
