package com.gmail.blubberalls.command.customargtypes;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import java.util.List;

public class ChoiceStringArgumentType extends SuggestedStringArgumentType {
    private static final DynamicCommandExceptionType ERROR_BAD_CHOICE = new DynamicCommandExceptionType(name -> {
        return new LiteralMessage(name + " is not a valid choice.");
    });


    public ChoiceStringArgumentType(List<String> choices) {
        super(choices);
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        String word = reader.readUnquotedString();

        if (!suggestions.contains(word))
            throw ERROR_BAD_CHOICE.create(word);

        return word;
    }

    @Override
    public <S> String parse(final StringReader reader, final S source) throws CommandSyntaxException {
        String word = reader.readUnquotedString();

        if (!suggestions.contains(word))
            throw ERROR_BAD_CHOICE.create(word);

        return word;
    }
}
