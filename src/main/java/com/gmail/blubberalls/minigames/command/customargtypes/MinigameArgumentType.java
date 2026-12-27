package com.gmail.blubberalls.minigames.command.customargtypes;

import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.MinigameState;
import com.gmail.blubberalls.minigames.Minigames;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class MinigameArgumentType implements CustomArgumentType<Minigame, String> {
    public static SimpleCommandExceptionType ERROR_NO_VALID_MINIGAME =  new SimpleCommandExceptionType(
            new LiteralMessage("Minigame could not be found")
    );
    public static DynamicCommandExceptionType ERROR_INVALID_MINIGAME_TYPE = new DynamicCommandExceptionType(minigameType -> {
        return new LiteralMessage("Must be a " + minigameType + " game");
    });
    public static DynamicCommandExceptionType ERROR_WRONG_STATE = new DynamicCommandExceptionType(minigameState -> {
        return new LiteralMessage("Invalid minigame state");
    });

    private String minigameType = null;
    private MinigameState minigameState = null;

    public MinigameArgumentType(String minigameType, MinigameState minigameState) {
        this.minigameType = minigameType;
        this.minigameState = minigameState;
    }

    public MinigameArgumentType(String minigameType) {
        this(minigameType, null);
    }

    public MinigameArgumentType() {
        this(null, null);
    }

    @Override
    public Minigame parse(StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        Minigame minigame = Minigames.getMinigame(name);

        if (minigame == null)
            throw ERROR_NO_VALID_MINIGAME.create();

        if (minigameType != null && !minigame.getMinigameName().equalsIgnoreCase(minigameType))
            throw ERROR_INVALID_MINIGAME_TYPE.create(minigameType);

        if (minigameState != null && minigame.getState() != minigameState)
            throw ERROR_WRONG_STATE.create(minigameState);

        return minigame;
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        Minigames.getActiveSessions().stream()
                .filter(minigame -> this.minigameType == null || minigame.getMinigameName().toLowerCase(Locale.ROOT).equals(minigameType.toLowerCase(Locale.ROOT)))
                .filter(minigame -> this.minigameState == null || minigame.getState() == this.minigameState)
                .filter(minigame -> minigame.getName().toLowerCase(Locale.ROOT).startsWith(builder.getRemainingLowerCase()))
                .forEach(minigame -> builder.suggest(minigame.getName()));

        return builder.buildFuture();
    }

}
