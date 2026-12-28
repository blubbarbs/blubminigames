package com.gmail.blubberalls.command.interfaces;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandArguments;
import org.bukkit.command.CommandSender;

import java.util.List;

public interface TabCompleter {
    List<String> onTabComplete(CommandSender sender, Command command, String partial, CommandArguments arguments);
}
