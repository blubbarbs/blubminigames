package com.gmail.blubberalls.minigames.mobhunt.command;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandArguments;
import com.gmail.blubberalls.command.interfaces.Executor;
import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.Minigames;
import com.gmail.blubberalls.minigames.mobhunt.MobHunt;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class JoinLobbyCommand implements Executor {
    @Override
    public int onCommand(CommandSender sender, Command command, CommandArguments args) {
        MobHunt mobhunt = (MobHunt) args.get("lobby", Minigame.class);
        Player player = (Player) sender;

        if (Minigames.isPlaying(player))
            throw new RuntimeException("Cannot join an arena while already playing a game");

        mobhunt.addPlayer(player);
        player.sendMessage("Joined lobby " + mobhunt.getName());

        return 1;
    }
}
