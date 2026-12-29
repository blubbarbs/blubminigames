package com.gmail.blubberalls.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public abstract class SimpleArgumentType<T> implements CustomArgumentType<T, String> {
    public abstract T parse(String value) throws CommandSyntaxException;
    public abstract List<String> listSuggestions(CommandSender sender, Command command, String partial, CommandArguments arguments);

    @Override
    public T parse(StringReader reader) throws CommandSyntaxException {
        return parse(reader.readUnquotedString());
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        if (context.getSource() instanceof CommandSourceStack stack) {
            Command command = CommandLoader.getCommandFromBrigadier(context.getNodes().getLast().getNode());
            List<String> suggestions = listSuggestions(stack.getSender(), command, builder.getRemaining(), new CommandArguments((CommandContext<CommandSourceStack>) context));

            suggestions.stream()
                    .filter(s -> s.toLowerCase(Locale.ROOT).startsWith(builder.getRemaining().toLowerCase()))
                    .forEach(builder::suggest);
        }

        return builder.buildFuture();
    }
}
