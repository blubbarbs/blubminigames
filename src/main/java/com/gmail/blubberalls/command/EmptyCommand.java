package com.gmail.blubberalls.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.bukkit.command.CommandSender;

class EmptyCommand extends Command {
    @Override
    public boolean executes() {
        return false;
    }

    @Override
    public int run(CommandSender sender, CommandArguments arguments) throws CommandSyntaxException {
        return 1;
    }
}
