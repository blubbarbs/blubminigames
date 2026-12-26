package com.gmail.blubberalls.minigames.mobhunt;

import com.gmail.blubberalls.minigames.Minigame;
import org.bukkit.entity.Player;

import java.util.UUID;

public class MobHunt extends Minigame {
    public MobHunt(String name, String description, UUID uuid) {
        super("MobHunt", "MobHunt", UUID.randomUUID());
    }

    @Override
    public void initializePlayer(Player player) {

    }

    @Override
    public void reinitializePlayer(Player player) {

    }

    @Override
    public void quitPlayer(Player player) {

    }

    @Override
    public void deinitializePlayer(Player player) {

    }
}
