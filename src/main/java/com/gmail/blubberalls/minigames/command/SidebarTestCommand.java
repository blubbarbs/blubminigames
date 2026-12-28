package com.gmail.blubberalls.minigames.command;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandArguments;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.bukkit.command.CommandSender;

public class SidebarTestCommand extends Command {
    @Override
    public int run(CommandSender sender, CommandArguments arguments) throws CommandSyntaxException {
        return 1;
    }
}
