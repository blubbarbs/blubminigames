package com.gmail.blubberalls.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;

import java.util.*;

public class CommandBuilderNode {
    ConfigurationSection section;
    String name;
    String description;
    String permission;
    String path;
    boolean isLiteral = true;
    boolean isPlayerOnly = true;
    CommandBuilderNode parent = null;
    HashMap<String, CommandBuilderNode> children = new LinkedHashMap<>();
    Command command = null;
    ArgumentType<?> argumentType;

    public CommandBuilderNode(CommandBuilderNode parent, ConfigurationSection section) {
        this.section = section;
        this.isLiteral = !(section.getName().startsWith("<") && section.getName().endsWith(">"));
        this.name = isLiteral ? section.getName() : section.getName().substring(1, section.getName().length() - 1);
        this.path = parent == null ? section.getName() : parent.path + "." + name;
        this.parent = parent;
        this.isPlayerOnly = section.getBoolean("player_only", true);
        this.description = section.getString("description");
        this.permission = section.getString("permission");
        this.argumentType = isLiteral ? null : ArgumentTypes.constructType(section);

        populateBranches();
        populateSequence();
        this.setCommand(new EmptyCommand());
    }

    public CommandBuilderNode(ConfigurationSection section) {
        this(null, section);
    }

    private void populateSequence() {
        ConfigurationSection sequentialSection = section.getConfigurationSection("sequence");

        if (sequentialSection == null)
            return;

        CommandBuilderNode current = this;

        for (String key : sequentialSection.getKeys(false)) {
            ConfigurationSection currentSection = sequentialSection.getConfigurationSection(key);
            current = current.createChild(currentSection);
        }
    }

    private void populateBranches() {
        ConfigurationSection branchesSection = section.getConfigurationSection("branches");

        if (branchesSection == null)
            return;

        for (String branchName : branchesSection.getKeys(false)) {
            if (branchName == "branches") {

            }

            ConfigurationSection branchSection = branchesSection.getConfigurationSection(branchName);
            createChild(branchSection);
        }
    }

    public void setCommand(Command command) {
        this.command = command;
        command.initialize(this);
    }

    public CommandNode<CommandSourceStack> build() {
        ArgumentBuilder<CommandSourceStack, ?> builder;

        if (this.isLiteral)
            builder = Commands.literal(name);
        else {
            RequiredArgumentBuilder<CommandSourceStack, ?> argumentBuilder = Commands.argument(name, argumentType);
            builder = argumentBuilder;

            if (command instanceof Suggestor suggestor) {
                argumentBuilder.suggests((context, suggestions) -> {
                    CommandSender sender =  context.getSource().getSender();
                    List<String> customSuggestions = suggestor.getSuggestions(sender, suggestions.getRemaining());

                    customSuggestions.stream()
                            .filter(s -> s.toLowerCase(Locale.ROOT).startsWith(suggestions.getRemainingLowerCase()))
                            .forEach(suggestions::suggest);

                    return suggestions.buildFuture();
                });
            }
        }

        if (this.command.hasRequirements())
            builder.requires(this.command::checkRequirements);

        if (this.command.executes()) {
            builder.executes((context) -> {
                return this.command.run(context.getSource().getSender(), new CommandArguments(context));
            });
        }

        for (CommandBuilderNode child : children.values()) {
            builder.then(child.build());
        }

        return builder.build();
    }

    public CommandBuilderNode getChild(Queue<String> path) {
        if (path.isEmpty())
            return this;

        CommandBuilderNode child = children.get(path.poll());

        if (child == null)
            return null;

        return child.getChild(path);
    }

    public CommandBuilderNode createChild(ConfigurationSection section) {
        CommandBuilderNode child = new CommandBuilderNode(this, section);
        children.put(child.name, child);

        return child;
    }

}
