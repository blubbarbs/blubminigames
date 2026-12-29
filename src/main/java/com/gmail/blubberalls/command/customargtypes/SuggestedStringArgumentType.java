package com.gmail.blubberalls.command.customargtypes;

import com.gmail.blubberalls.command.CommandArguments;
import com.gmail.blubberalls.command.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.bukkit.command.CommandSender;

import java.util.List;

public class SuggestedStringArgumentType extends ArgumentType<String> {
    protected final List<String> suggestions;

    public SuggestedStringArgumentType(List<String> suggestions) {
        this.suggestions = suggestions;
    }

    @Override
    public String parse(String value) throws CommandSyntaxException {
        return value;
    }

    @Override
    public List<String> listSuggestions(CommandSender sender, String partial, CommandArguments arguments) {
        return suggestions;
    }
}
