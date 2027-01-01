package com.gmail.blubberalls.minigames.mobhunt;

import com.gmail.blubberalls.command.CommandLoader;
import com.gmail.blubberalls.minigames.Minigame;
import com.gmail.blubberalls.minigames.MinigameState;
import com.gmail.blubberalls.minigames.Minigames;
import com.gmail.blubberalls.minigames.WorldWizard;
import com.gmail.blubberalls.minigames.mobhunt.command.CreateLobbyCommand;
import com.gmail.blubberalls.minigames.mobhunt.command.JoinLobbyCommand;
import org.bukkit.entity.Player;

public class MobHunt extends Minigame {
    private WorldWizard worldWizard;

    public static MobHunt create(String name) {
        MobHunt mobHunt = new MobHunt(name);
        if (!Minigames.register(mobHunt))
            return null;

        return mobHunt;
    }

    protected MobHunt(String name) {
        super(name, "mobhunt");
        this.worldWizard = new WorldWizard(Minigames.getInstance(), "mobhunt/map", name);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.broadcastMessage("Copying map...");
        this.worldWizard.copyAsync(this::run);
    }

    @Override
    public void run() {
        super.run();
        for (Player player : this.getPlayers()) {
            player.teleport(worldWizard.getWorld().getSpawnLocation());
        }
        this.broadcastMessage("MINIGAME NOW RUNNING");
    }

    @Override
    public void end() {
        super.end();
        worldWizard.delete();
    }

    @Override
    public void initializePlayer(Player player) {
        player.sendMessage("Initialized");
    }

    public static void registerCommands() {
        CommandLoader.getCommand(Minigames.getInstance(), "mh-lobby-start").setExecutor((sender, command, args) -> {
           Minigame minigame =  args.get("lobby", Minigame.class);

           minigame.start();
           return 1;
        });
        CommandLoader.getCommand(Minigames.getInstance(), "mh-create").setExecutor(new CreateLobbyCommand());
        CommandLoader.getCommand(Minigames.getInstance(), "mh-lobby-join").setExecutor(new JoinLobbyCommand());
    }
}
