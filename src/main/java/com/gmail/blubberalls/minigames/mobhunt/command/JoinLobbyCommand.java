package com.gmail.blubberalls.minigames.mobhunt.command;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.minigames.Minigame;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;

public class JoinLobbyCommand extends Command {
    @Override
    public void run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Player player = (Player) context.getSource().getExecutor();
        Minigame minigame = context.getArgument("name", Minigame.class);

        player.sendMessage("Joined lobby" + minigame.getName());
        player.sendMessage("Command path: " + getPath());
    }
}
