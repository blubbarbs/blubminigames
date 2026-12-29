package com.gmail.blubberalls.minigames.mobhunt;

import com.gmail.blubberalls.command.CommandLoader;
import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.Minigames;
import com.gmail.blubberalls.minigames.mobhunt.command.CreateLobbyCommand;
import com.gmail.blubberalls.minigames.mobhunt.command.JoinLobbyCommand;
import org.bukkit.entity.Player;

public class MobHunt extends Minigame {
    public static MobHunt create(String name) {
        MobHunt mobHunt = new MobHunt(name);
        if (!Minigames.register(mobHunt))
            return null;

        return mobHunt;
    }

    protected MobHunt(String name) {
        super(name, "mobhunt");
    }

    @Override
    public void initializePlayer(Player player) {

    }

    public static void registerCommands() {
        CommandLoader.getCommand(Minigames.getInstance(), "mh-create").setExecutor(new CreateLobbyCommand());
        CommandLoader.getCommand(Minigames.getInstance(), "mh-lobby-join").setExecutor(new JoinLobbyCommand());
    }
}
