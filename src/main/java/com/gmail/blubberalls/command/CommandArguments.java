package com.gmail.blubberalls.command;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.block.BlockPredicate;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.predicate.ItemStackPredicate;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.PlayerProfileListResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.math.BlockPosition;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class CommandArguments {
    private CommandContext<CommandSourceStack> context;

    public CommandArguments(CommandContext<CommandSourceStack> context) {
        this.context = context;
    }

    public <V> V get(String name, Class<V> clazz) {
        return context.getArgument(name, clazz);
    }

    public String getString(String name) {
        return context.getArgument(name, String.class);
    }

    public Component getComponent(String name) {
        return context.getArgument(name, Component.class);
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

    public List<Player> getPlayers(String name) throws CommandSyntaxException {
        return context.getArgument(name, PlayerSelectorArgumentResolver.class).resolve(context.getSource());
    }

    public List<PlayerProfile> getPlayerProfiles(String name) throws CommandSyntaxException {
        return context.getArgument(name, PlayerProfileListResolver.class).resolve(context.getSource()).stream().toList();
    }

    public Entity getEntity(String name) throws CommandSyntaxException {
        return context.getArgument(name, EntitySelectorArgumentResolver.class).resolve(context.getSource()).getFirst();
    }

    public List<Entity> getEntities(String name) throws CommandSyntaxException {
        return context.getArgument(name, EntitySelectorArgumentResolver.class).resolve(context.getSource());
    }

    public Location getLocation(String name) throws CommandSyntaxException {
        return context.getArgument(name, FinePositionResolver.class).resolve(context.getSource()).toLocation(context.getSource().getLocation().getWorld());
    }

    public Block getBlock(String name) throws CommandSyntaxException {
        BlockPosition blockPos =  context.getArgument(name, BlockPositionResolver.class).resolve(context.getSource()).toBlock();

        return blockPos.toLocation(context.getSource().getLocation().getWorld()).getBlock();
    }

    public BlockState getBlockState(String name) {
        return context.getArgument(name, BlockState.class);
    }

    public BlockPredicate getBlockPredicate(String name) {
        return context.getArgument(name, BlockPredicate.class);
    }

    public ItemStack getItemStack(String name) {
        return context.getArgument(name, ItemStack.class);
    }

    public ItemStackPredicate getItemPredicate(String name) {
        return context.getArgument(name, ItemStackPredicate.class);
    }


}
