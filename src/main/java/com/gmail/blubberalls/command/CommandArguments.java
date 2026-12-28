package com.gmail.blubberalls.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import org.bukkit.entity.Player;

public class CommandArguments {
    private CommandContext<CommandSourceStack> context;

    public CommandArguments(CommandContext<CommandSourceStack> context) {
        this.context = context;
    }

    public CommandContext<CommandSourceStack> getContext() {
        return context;
    }

    public <V> V get(String name, Class<V> clazz) {
        return context.getArgument(name, clazz);
    }

    public String getString(String name) {
        return context.getArgument(name, String.class);
    }

    public int getInt(String name) {
        return context.getArgument(name, Integer.class);
    }

    public float getFloat(String name) {
        return context.getArgument(name, Float.class);
    }

    public double getDouble(String name) {
        return context.getArgument(name, Double.class);
    }

    public boolean getBoolean(String name) {
        return context.getArgument(name, Boolean.class);
    }

    public Player getPlayer(String name) throws CommandSyntaxException {
        return context.getArgument(name, PlayerSelectorArgumentResolver.class).resolve(context.getSource()).getFirst();
    }
}
