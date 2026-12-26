package com.gmail.blubberalls.minigames;

import com.gmail.blubberalls.ezpdc.PDC;
import com.jeff_media.morepersistentdatatypes.DataType;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.UUID;

public abstract class Minigame {
    public static PDC.Key<UUID> MINIGAME_KEY = new PDC.Key<UUID>("minigame", DataType.UUID);

    private String name;
    private String description;
    private UUID uuid;
    private ArrayList<Player> players = new ArrayList<>();

    public Minigame(String name, String description, UUID uuid) {
        this.name = name;
        this.description = description;
        this.uuid = uuid;
    }

    public void addPlayer(Player player) {
        players.add(player);
        PDC.set(player, MINIGAME_KEY, this.uuid);
        initializePlayer(player);
    }

    public void removePlayer(Player player) {
        players.remove(player);
        PDC.remove(player, MINIGAME_KEY);
        deinitializePlayer(player);
    }

    public void broadcastMessage(String message) {
        for (Player player : players) {
            player.sendMessage(Component.text("[" + this.name + "] " + message));
        }
    }

    public abstract void initializePlayer(Player player);
    public abstract void reinitializePlayer(Player player);
    public abstract void quitPlayer(Player player);
    public abstract void deinitializePlayer(Player player);

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (PDC.has(event.getPlayer(), MINIGAME_KEY) && PDC.get(event.getPlayer(), MINIGAME_KEY) == this.uuid) {
            reinitializePlayer(event.getPlayer());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        quitPlayer(event.getPlayer());
    }
}
