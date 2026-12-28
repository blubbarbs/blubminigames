package com.gmail.blubberalls.command.interfaces;

import com.gmail.blubberalls.command.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;

import java.util.concurrent.CompletableFuture;

public interface BrigadierTabCompleter {
    CompletableFuture<Suggestions> getSuggestions(Command command,
                                                  CommandContext<CommandSourceStack> context,
                                                  SuggestionsBuilder builder) throws CommandSyntaxException;
}
