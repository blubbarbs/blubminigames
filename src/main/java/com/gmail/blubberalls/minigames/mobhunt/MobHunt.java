package com.gmail.blubberalls.minigames.mobhunt;

import com.gmail.blubberalls.command.CommandLoader;
import com.gmail.blubberalls.minigames.BlubMinigames;
import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.mobhunt.command.CreateLobbyCommand;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.entity.Player;

import java.util.UUID;

public class MobHunt extends Minigame {
    public MobHunt() {
        super("MobHunt", "MobHunt", UUID.randomUUID());
    }

    public static void buildCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandLoader.registerCommand(dispatcher, BlubMinigames.getInstance(), "mobhunt.createlobby", new CreateLobbyCommand());
    }


}
