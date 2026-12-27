package com.gmail.blubberalls.minigames.mobhunt.command;

import com.gmail.blubberalls.command.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;

public class CreateLobbyCommand extends Command {
    @Override
    public void run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        context.getSource().sendRichReply("Hello!" + context.getArgument("name", String.class));
    }
}
