package com.gmail.blubberalls.minigames.mobhunt.command;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandArguments;
import com.gmail.blubberalls.command.interfaces.Executor;
import com.gmail.blubberalls.minigames.Minigames;
import com.gmail.blubberalls.minigames.mobhunt.MobHunt;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

public class CreateLobbyCommand implements Executor {
    @Override
    public int onCommand(CommandSender sender, Command command, CommandArguments args) {

        Bukkit.getLogger().info("creating ");
        MobHunt mobHunt = MobHunt.create(args.getString("lobby"));

        if (mobHunt == null)
            throw new RuntimeException("Minigame already registered");

        sender.sendMessage("Lobby " + mobHunt.getName() + " successfully created.");
        return 0;
    }
}
