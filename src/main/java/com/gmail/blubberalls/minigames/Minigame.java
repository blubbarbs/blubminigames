package com.gmail.blubberalls.minigames;

import com.gmail.blubberalls.ezpdc.PDC;
import com.jeff_media.morepersistentdatatypes.DataType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.UUID;

public abstract class Minigame implements Listener {
    public static PDC.Key<UUID> MINIGAME_KEY = new PDC.Key<UUID>("minigame", DataType.UUID);

    private String name;
    private String description;
    private UUID uuid;
    private ArrayList<Player> players = new ArrayList<>();
    private MinigameState state = MinigameState.LOBBY;

    public Minigame(String name, String description, UUID uuid) {
        this.name = name;
        this.description = description;
        this.uuid = uuid;
    }

    public void start() {
        state = MinigameState.INITIALIZE;

        Bukkit.getPluginManager().registerEvents(this, BlubMinigames.getInstance());
        initialize();

        state = MinigameState.RUNNING;
    }

    public void end() {
        state = MinigameState.DEINITIALIZE;

        deinitialize();
        HandlerList.unregisterAll(this);

        state = MinigameState.DEINITIALIZE;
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

    public void initialize() {}
    public void initializePlayer(Player player) {}
    public void reinitializePlayer(Player player) {}
    public void quitPlayer(Player player) {}
    public void deinitializePlayer(Player player) {}
    public void deinitialize() {}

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
