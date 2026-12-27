package com.gmail.blubberalls.minigames.mobhunt.command;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.mobhunt.MobHunt;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;

public class JoinLobbyCommand extends Command {
    @Override
    public void run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Player player = (Player) context.getSource().getExecutor();
        MobHunt minigame = (MobHunt) context.getArgument("name", Minigame.class);

        minigame.addPlayer(player);
        player.sendMessage("Joined lobby" + minigame.getName());
    }
}
