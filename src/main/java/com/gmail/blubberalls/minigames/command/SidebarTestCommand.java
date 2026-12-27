package com.gmail.blubberalls.minigames.command;

import com.gmail.blubberalls.command.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;

public class SidebarTestCommand extends Command {
    @Override
    public void run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String sidebarName = context.getArgument("name", String.class);
        Player player = (Player) context.getSource().getExecutor();

        player.sendMessage("Name: " + sidebarName);
    }
}
