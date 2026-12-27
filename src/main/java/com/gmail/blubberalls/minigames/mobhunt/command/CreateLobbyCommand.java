package com.gmail.blubberalls.minigames.mobhunt.command;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.Minigames;
import com.gmail.blubberalls.minigames.mobhunt.MobHunt;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;

public class CreateLobbyCommand extends Command {
    @Override
    public void run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Player player = (Player) context.getSource().getExecutor();

        if (Minigames.isPlaying(player))
            throw Minigames.ERROR_ALREADY_PLAYING_MINIGAME.create();

        String name = context.getArgument("name", String.class);
        MobHunt minigame = MobHunt.create(name);

        player.sendMessage("Created lobby " + name + " with UUID " + minigame.getUUID().toString());
        player.sendMessage("ACTIVE SESSIONS: " + Minigames.getActiveSessions().size());
    }
}
