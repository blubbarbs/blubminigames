package com.gmail.blubberalls.command;

import org.bukkit.command.CommandSender;

import java.util.List;

public interface Suggestor {
    public List<String> getSuggestions(CommandSender sender, String partial);
}
