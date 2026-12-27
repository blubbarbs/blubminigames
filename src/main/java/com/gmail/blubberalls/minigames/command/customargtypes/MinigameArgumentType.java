package com.gmail.blubberalls.minigames.command.customargtypes;

import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.Minigames;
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

public class MinigameArgumentType implements CustomArgumentType<Minigame, String> {
    private String minigameType = null;

    public MinigameArgumentType(String minigameType) {
        this.minigameType = minigameType;
    }

    public MinigameArgumentType() {
        this(null);
    }

    @Override
    public Minigame parse(StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        Minigame minigame = Minigames.getMinigame(name);

        return minigame;
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        List<String> minigames = null;

        if (minigameType != null) {
            minigames = Minigames.getActiveSessions().stream().filter(minigame -> minigame.getMinigameName().toLowerCase(Locale.ROOT).equals(minigameType.toLowerCase(Locale.ROOT))).map(Minigame::getName).toList();
        }
        else {
            minigames = Minigames.getActiveSessions().stream().map(Minigame::getName).toList();
        }

        minigames.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(builder.getRemainingLowerCase())).forEach(builder::suggest);

        return builder.buildFuture();
    }

}
