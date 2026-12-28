package com.gmail.blubberalls.command.interfaces;

import com.gmail.blubberalls.command.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;

public interface BrigadierExecutor {
    int onCommand(Command command, CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
}
