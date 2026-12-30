package com.gmail.blubberalls.command;

import com.gmail.blubberalls.command.interfaces.*;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Queue;

public class CommandAlias extends Command {
    private String alias;
    Command command;

    CommandAlias(String alias, Command aliased) {
        super();
        this.alias = alias;
        this.command = aliased;
    }

    @Override
    ConfigurationSection getConfigurationSection() {
        return command.getConfigurationSection();
    }

    @Override
    public Plugin getPlugin() {
        return command.getPlugin();
    }

    @Override
    public String getName() {
        return command.getName();
    }

    @Override
    public String getAlias() {
        return alias;
    }

    @Override
    public List<String> getAliases() {
        return List.of();
    }

    @Override
    public List<CommandAlias> getAliasCommands() {
        return List.of();
    }

    @Override
    public String getTag() {
        return command.getTag();
    }

    @Override
    public String getPath() {
        return command.getPath();
    }

    @Override
    public String getDescription() {
        return command.getDescription();
    }

    @Override
    public String getPermission() {
        return command.getPermission();
    }

    @Override
    public boolean isLiteral() {
        return command.isLiteral();
    }

    @Override
    public boolean isPlayerOnly() {
        return command.isPlayerOnly();
    }

    @Override
    public boolean isAlias() {
        return true;
    }

    @Override
    public boolean hasExecutor() {
        return command.hasExecutor();
    }

    @Override
    public boolean hasTabCompleter() {
        return command.hasTabCompleter();
    }

    @Override
    public boolean hasRequirement() {
        return command.hasRequirement();
    }

    @Override
    public Command getParent() {
        return command.getParent();
    }

    public Command getCommand() {
        return command;
    }

    @Override
    public Command getChild(Queue<String> path) {
        return command.getChild(path);
    }

    @Override
    public List<Command> getChildren() {
        return command.getChildren();
    }

    @Override
    public Command createChild(ConfigurationSection section) {
        throw new UnsupportedOperationException("Aliased commands cannot create children");
    }

    @Override
    public Command setExecutor(Executor executor) {
        throw new UnsupportedOperationException("Aliased commands cannot set executor");
    }

    @Override
    public Command setTabCompleter(TabCompleter completer) {
        throw new UnsupportedOperationException("Aliased commands cannot set tab completer");
    }

    @Override
    public Command setRequirement(Requirement requirement) {
        throw new UnsupportedOperationException("Aliased commands cannot set requirement");
    }

    @Override
    public Command setBrigadierExecutor(BrigadierExecutor executor) {
        throw new UnsupportedOperationException("Aliased commands cannot set executor");
    }

    @Override
    public Command setBrigadierTabCompleter(BrigadierTabCompleter tabCompleter) {
        throw new UnsupportedOperationException("Aliased commands cannot set TabCompleter");
    }

    @Override
    public Command setBrigadierRequirement(BrigadierRequirement requirement) {
        throw new UnsupportedOperationException("Aliased commands cannot set requirement");
    }

    @Override
    void build() {
        LiteralArgumentBuilder<CommandSourceStack> aliasBuilder = Commands.literal(alias);

        if (command.executor != null) {
            aliasBuilder.executes(commandSourceStack -> {
                return command.executor.onCommand(this, commandSourceStack);
            });
        }

        aliasBuilder.requires(new RequirementWrapper(this, command.requirement));
        this.brigadierNode = aliasBuilder.build();
    }
}
