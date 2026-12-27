package com.gmail.blubberalls.command.customargtypes;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class SuggestedStringArgumentType implements CustomArgumentType<String, String> {
    protected final List<String> suggestions;

    public SuggestedStringArgumentType(List<String> suggestions) {
        this.suggestions = suggestions;
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException  {
        return reader.readUnquotedString();
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.string();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        suggestions.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(builder.getRemainingLowerCase())).forEach(builder::suggest);

        return builder.buildFuture();
    }
}
