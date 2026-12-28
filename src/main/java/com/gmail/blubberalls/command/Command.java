package com.gmail.blubberalls.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public abstract class Command {
    private CommandBuilderNode node = null;
    private String name = null;
    private String path = null;
    private String description = null;
    private String permission = null;

    void initialize(CommandBuilderNode node) {
        this.node = node;
        this.name = node.name;
        this.path = node.path;
        this.description = node.description;
        this.permission = node.permission;
    }

    public boolean executes() {
        return true;
    }

    public boolean hasRequirements() {
        return true;
    }

    public boolean isInitialized() {
        return node != null;
    }

    public String getName() {
        return name;
    }

    public String getPath() {
        return path;
    }

    public String getDescription() {
        return description;
    }

    public String getPermission() {
        return permission;
    }

    public boolean checkRequirements(CommandSourceStack source) {
        return checkRequirements(source.getSender());
    }

    public boolean checkRequirements(CommandSender sender) {
        if (!node.isPlayerOnly || !(sender instanceof Player player))
            return true;

        return permission == null || player.hasPermission(permission);
    }

    public abstract int run(CommandSender sender, CommandArguments arguments) throws CommandSyntaxException;
}
