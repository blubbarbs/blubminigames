package com.gmail.blubberalls.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;

import java.util.Collections;
import java.util.List;

public abstract class Command {
    public abstract void run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    public boolean requires(CommandSourceStack source) {
        return true;
    }
    public List<String> getSuggestions(CommandContext<CommandSourceStack> context, String argument, String partial) {
        return Collections.emptyList();
    };

}
