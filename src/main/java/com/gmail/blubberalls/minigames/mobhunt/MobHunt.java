package com.gmail.blubberalls.minigames.mobhunt;

import com.gmail.blubberalls.command.CommandLoader;
import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.Minigames;
import com.gmail.blubberalls.minigames.mobhunt.command.CreateLobbyCommand;
import org.bukkit.entity.Player;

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

    public static void registerCommands() {
        CommandLoader.getCommand(Minigames.getInstance(), "mobhunt.arena.arena.join").setExecutor(new CreateLobbyCommand());
    }
}
