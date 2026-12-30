package com.gmail.blubberalls.command;

import com.gmail.blubberalls.command.interfaces.*;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Predicate;

public class Command implements Iterable<Command> {
    private static class CommandIterator implements Iterator<Command> {
        private Stack<Command> stack = new Stack<>();

        public CommandIterator(Command start) {
            stack.push(start);
        }

        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        @Override
        public Command next() {
            Command next = stack.pop();

            for (Command command : next.getChildren()) {
                stack.push(command);
            }

            return next;
        }
    }

    @Override
    public @NotNull Iterator<Command> iterator() {
        return new CommandIterator(this);
    }

    // Using the requirement callback as a way to retrieve Commands from Brigadier CommandNodes
    static class RequirementWrapper implements Predicate<CommandSourceStack> {
        public Command command;
        private BrigadierRequirement requirement = null;

        public RequirementWrapper(Command command, BrigadierRequirement requirement) {
            this.command = command;
            this.requirement = requirement;
        }

        public Command getCommand() {
            return command;
        }

        @Override
        public boolean test(CommandSourceStack commandSourceStack) {
            if (requirement == null) {
                return true;
            }
            return requirement.testRequirement(command, commandSourceStack);
        }
    }

    public static final Requirement DEFAULT_REQUIREMENT = (command, sender) -> {
        if (command.isPlayerOnly && !(sender instanceof Player))
            return false;

        if (command.permission != null && sender instanceof Player player && !player.hasPermission(command.permission))
            return false;

        return true;
    };
    public static final BrigadierRequirement DEFAULT_REQUIREMENT_BRIGADIER = (command, source) -> {
        return DEFAULT_REQUIREMENT.testRequirement(command, source.getSender());
    };

    private Plugin plugin;
    private ConfigurationSection section;
    private String name;
    private String tag;
    private String description;
    private String permission;
    private String path;
    private List<String> aliases;
    private boolean isLiteral = true;
    private boolean isPlayerOnly = true;
    private Command parent = null;
    private ArgumentType<?> argumentType;
    protected CommandNode<CommandSourceStack> brigadierNode;
    private BrigadierExecutor executor = null;
    private BrigadierTabCompleter tabCompleter = null;
    private BrigadierRequirement requirement = DEFAULT_REQUIREMENT_BRIGADIER;
    private HashMap<String, Command> children;
    private List<CommandAlias> aliasCommands;

    Command(Command parent, Plugin plugin, ConfigurationSection section) {
        this.plugin = plugin;
        this.section = section;
        this.isLiteral = !(section.getName().startsWith("<") && section.getName().endsWith(">"));
        this.tag = section.getString("tag", null);
        this.name = isLiteral ? section.getName() : section.getName().substring(1, section.getName().length() - 1);
        this.path = parent == null ? section.getName() : parent.path + "." + name;
        this.parent = parent;
        this.isPlayerOnly = section.getBoolean("player_only", parent == null || parent.isPlayerOnly);
        this.description = section.getString("description");
        this.permission = section.getString("permission");
        this.argumentType = isLiteral ? null : CommandLoader.constructArgumentType(this);
        this.children = new LinkedHashMap<>();
        this.aliases = this.isLiteral ? section.getStringList("aliases") : List.of();
        this.aliasCommands = new ArrayList<>();
        for (String alias : aliases) {
            this.aliasCommands.add(new CommandAlias(alias, this));
        }

        populateBranches();
        populateSequence();
    }

    Command() {}

    private void populateSequence() {
        ConfigurationSection sequentialSection = section.getConfigurationSection("sequence");

        if (sequentialSection == null)
            return;

        Command current = this;

        for (String key : sequentialSection.getKeys(false)) {
            ConfigurationSection currentSection = sequentialSection.getConfigurationSection(key);

            if (currentSection == null)
                continue;

            current = current.createChild(currentSection);
        }
    }

    private void populateBranches() {
        ConfigurationSection branchesSection = section.getConfigurationSection("branches");

        if (branchesSection == null)
            return;

        for (String branchName : branchesSection.getKeys(false)) {
            ConfigurationSection branchSection = branchesSection.getConfigurationSection(branchName);

            if (branchSection == null)
                continue;

            createChild(branchSection);
        }
    }

    ConfigurationSection getConfigurationSection() {
        return section;
    }

    public Plugin getPlugin() {
        return plugin;
    }

    public String getName() {
        return name;
    }

    public List<String> getAliases() {
        return this.aliases;
    }

    public List<CommandAlias> getAliasCommands() {
        return this.aliasCommands;
    }

    public String getTag() {
        return tag;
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

    public boolean isLiteral() {
        return isLiteral;
    }

    public boolean isPlayerOnly() {
        return isPlayerOnly;
    }

    public boolean isAlias() {
        return false;
    }

    public boolean hasExecutor() {
        return executor != null;
    }

    public boolean hasTabCompleter() {
        return tabCompleter != null;
    }

    public boolean hasRequirement() {
        return requirement != null;
    }

    public Command getParent() {
        return parent;
    }

    public Command getChild(Queue<String> path) {
        if (path.isEmpty())
            return this;

        Command child = children.get(path.poll());

        if (child == null)
            return null;

        return child.getChild(path);
    }

    public List<Command> getChildren() {
        return new ArrayList<>(children.values());
    }

    public Command createChild(ConfigurationSection section) {
        Command child = new Command(this, this.plugin, section);
        children.put(child.name, child);

        return child;
    }

    public CommandNode<CommandSourceStack> getBrigadierNode() {
        return brigadierNode;
    }

    public Command setExecutor(Executor executor) {
        this.executor = (command, context) -> {
            return executor.onCommand(context.getSource().getSender(), this, new CommandArguments(context));
        };

        return this;
    }

    public Command setTabCompleter(TabCompleter tabCompleter) {
        this.tabCompleter = ( command, context, suggestions) -> {
            CommandSender sender =  context.getSource().getSender();
            List<String> customSuggestions = tabCompleter.onTabComplete(sender, this, suggestions.getRemaining(), new CommandArguments(context));

            customSuggestions.stream()
                    .filter(s -> s.toLowerCase(Locale.ROOT).startsWith(suggestions.getRemainingLowerCase()))
                    .forEach(suggestions::suggest);

            return suggestions.buildFuture();
        };

        return this;
    }

    public Command setRequirement(Requirement requirement) {
        this.requirement = (command, source) -> {
            return requirement.testRequirement(command, source.getSender());
        };
        return this;
    }

    public Command setBrigadierExecutor(BrigadierExecutor executor) {
        this.executor = executor;
        return this;
    }

    public Command setBrigadierTabCompleter(BrigadierTabCompleter tabCompleter) {
        this.tabCompleter = tabCompleter;
        return this;
    }

    public Command setBrigadierRequirement(BrigadierRequirement requirement) {
        this.requirement = requirement;
        return this;
    }

    void build() {
        ArgumentBuilder<CommandSourceStack, ?> builder;

        if (this.isLiteral)
            builder = Commands.literal(name);
        else {
            RequiredArgumentBuilder<CommandSourceStack, ?> argumentBuilder = Commands.argument(name, argumentType);
            builder = argumentBuilder;

            if (tabCompleter != null)
                argumentBuilder.suggests((context, suggestions) -> {
                    return this.tabCompleter.getSuggestions(this, context, suggestions);
                });
        }

        builder.requires(new RequirementWrapper(this, requirement));

        if (this.executor != null)
            builder.executes(context -> {
                return this.executor.onCommand(this, context);
            });

        this.brigadierNode = builder.build();

        for (CommandAlias alias : aliasCommands) {
            alias.build();
        }

        for (Command child : children.values()) {
            child.build();
            this.brigadierNode.addChild(child.getBrigadierNode());

            for (CommandAlias alias : child.getAliasCommands()) {
                this.brigadierNode.addChild(alias.getBrigadierNode());
            }
        }

        for (Command child : children.values()) {
            for (CommandAlias alias : aliasCommands) {
                alias.getBrigadierNode().addChild(child.getBrigadierNode());

                for (CommandAlias childAlias : child.getAliasCommands()) {
                    alias.getBrigadierNode().addChild(childAlias.getBrigadierNode());
                }
            }
        }
    }

}
