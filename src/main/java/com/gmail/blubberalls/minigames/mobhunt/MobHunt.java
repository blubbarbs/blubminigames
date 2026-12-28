package com.gmail.blubberalls.minigames.mobhunt;

import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandLoader;
import com.gmail.blubberalls.minigames.Minigames;
import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.mobhunt.command.CreateLobbyCommand;
import com.gmail.blubberalls.minigames.mobhunt.command.JoinLobbyCommand;
import com.mojang.brigadier.CommandDispatcher;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class MobHunt extends Minigame {
    public static MobHunt create(String name) {
        return new MobHunt(name);
    }

    protected MobHunt(String name) {
        super(name, "mobhunt");
    }

    @Override
    public void initializePlayer(Player player) {

    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandLoader.registerCommand(dispatcher, Minigames.getInstance(), "mobhunt.create", new CreateLobbyCommand());
        CommandLoader.registerCommand(dispatcher, Minigames.getInstance(), "mobhunt.join", new JoinLobbyCommand());
    }
}
