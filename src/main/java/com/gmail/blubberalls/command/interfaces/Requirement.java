package com.gmail.blubberalls.command.interfaces;

import com.gmail.blubberalls.command.Command;
import org.bukkit.command.CommandSender;

public interface Requirement {
    boolean testRequirement(Command command, CommandSender sender);
}
