package com.gmail.blubberalls.minigames.mobhunt.command;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandArguments;
import com.gmail.blubberalls.command.interfaces.Executor;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.bukkit.command.CommandSender;

public class CreateLobbyCommand implements Executor {
    @Override
    public int onCommand(CommandSender sender, Command command, CommandArguments args) {
        sender.sendMessage("Successful command");

        return 0;
    }
}
