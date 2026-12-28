package com.gmail.blubberalls.minigames.command;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandArguments;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.math.Position;
import org.bukkit.command.CommandSender;

public class TestCommand extends Command {
    @Override
    public int run(CommandSender sender, CommandArguments arguments) throws CommandSyntaxException {
        sender.sendMessage("The big test " + this.getPath());
        return 1;
    }
}
