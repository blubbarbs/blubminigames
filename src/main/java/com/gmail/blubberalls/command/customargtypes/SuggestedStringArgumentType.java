package com.gmail.blubberalls.command.customargtypes;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandArguments;
import com.gmail.blubberalls.command.SimpleArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.bukkit.command.CommandSender;

import java.util.List;

public class SuggestedStringArgumentType extends SimpleArgumentType<String> {
    protected final List<String> suggestions;

    public SuggestedStringArgumentType(List<String> suggestions) {
        this.suggestions = suggestions;
    }

    @Override
    public String parse(String value) throws CommandSyntaxException {
        return value;
    }

    @Override
    public List<String> listSuggestions(CommandSender sender, Command command, String partial, CommandArguments arguments) {
        return suggestions;
    }
}
