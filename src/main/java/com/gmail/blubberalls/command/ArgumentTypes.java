package com.gmail.blubberalls.command;

import com.gmail.blubberalls.command.customargtypes.SuggestedStringArgumentType;
import com.gmail.blubberalls.command.customargtypes.ChoiceStringArgumentType;
import com.mojang.brigadier.arguments.*;

import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

public class ArgumentTypes {
    private static final HashMap<String, Function<ConfigurationSection, ArgumentType<?>>> ARGUMENT_TYPES = new HashMap<>();

    public static void registerType(String name, ArgumentType<?> type) {
        ARGUMENT_TYPES.put(name, section -> type);
    }

    public static void registerType(String name, Function<ConfigurationSection, ArgumentType<?>> function) {
        ARGUMENT_TYPES.put(name, function);
    }

    static {
        registerType(null, StringArgumentType.word());
        registerType("string", (ConfigurationSection section) -> {
            if (section.contains("suggestions")) {
                List<String> suggestions = section.getStringList("suggestions");
                return new SuggestedStringArgumentType(suggestions);
            }
            else {
                return StringArgumentType.word();
            }
        });
        registerType("choices", (ConfigurationSection section) -> {
            if (section.contains("choices")) {
                List<String> choices = section.getStringList("choices");
                return new ChoiceStringArgumentType(choices);
            }
            else {
                return StringArgumentType.word();
            }
        });
        registerType("greedy_string", StringArgumentType.greedyString());
        registerType("quoted_string", StringArgumentType.string());
        registerType("bool", BoolArgumentType.bool());
        registerType("int", (ConfigurationSection section) ->
                IntegerArgumentType.integer(
                        section.getInt("min", Integer.MIN_VALUE),
                        section.getInt("max", Integer.MAX_VALUE)
                )
        );
        registerType("long", (ConfigurationSection section) ->
                LongArgumentType.longArg(
                        section.getLong("min", Long.MIN_VALUE),
                        section.getLong("max", Long.MAX_VALUE)
                )
        );
        registerType("float", (ConfigurationSection section) ->
                FloatArgumentType.floatArg(
                        (float) section.getDouble("min", -Float.MAX_VALUE),
                        (float) section.getDouble("max", Float.MAX_VALUE)
                )
        );
        registerType("double", (ConfigurationSection section) ->
                DoubleArgumentType.doubleArg(
                        section.getDouble("min", -Double.MAX_VALUE),
                        section.getDouble("max", Double.MAX_VALUE)
                )
        );
        registerType("player", io.papermc.paper.command.brigadier.argument.ArgumentTypes.player());
        registerType("pos", io.papermc.paper.command.brigadier.argument.ArgumentTypes.finePosition());
        registerType("block_pos", io.papermc.paper.command.brigadier.argument.ArgumentTypes.blockPosition());
    }

    public static boolean isRegistered(String type) {
        return ARGUMENT_TYPES.containsKey(type);
    }

    public static ArgumentType<?> constructType(ConfigurationSection section) {
        if (!isRegistered(section.getString("type")))
            throw new RuntimeException("Invalid type: " + section.getString("type"));

        return ARGUMENT_TYPES.get(section.getString("type")).apply(section);
    }

}
