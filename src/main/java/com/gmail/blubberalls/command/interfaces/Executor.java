package com.gmail.blubberalls.command.interfaces;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandArguments;
import org.bukkit.command.CommandSender;

public interface Executor {
    int onCommand(CommandSender sender, Command command, CommandArguments args);
}
