package com.gmail.blubberalls.minigames;

import com.gmail.blubberalls.ezpdc.PDC;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class Minigame implements Listener {
    private String name;
    private String minigameName;
    private String description;
    private UUID uuid;
    private ArrayList<Player> players = new ArrayList<>();
    private MinigameState state = MinigameState.LOBBY;
    private World world;

    protected Minigame(String sessionName, String minigameName) {
        this.name = sessionName;
        this.minigameName = minigameName;
        this.description = description;
        this.uuid = UUID.randomUUID();
        Minigames.register(this);
    }

    public UUID getUUID() {
        return uuid;
    }

    public List<Player> getPlayers() {
        return (List<Player>) players.clone();
    }

    public String getName() {
        return name;
    }

    public String getMinigameName() {
        return minigameName;
    }

    public MinigameState getState() {
        return state;
    }

    public void start() {
        state = MinigameState.INITIALIZE;

        Bukkit.getPluginManager().registerEvents(this, Minigames.getInstance());
        initialize();

        state = MinigameState.RUNNING;
    }

    public void end() {
        state = MinigameState.DEINITIALIZE;

        deinitialize();
        HandlerList.unregisterAll(this);

        state = MinigameState.END;
        Minigames.deregister(this);
    }

    public void addPlayer(Player player) {
        players.add(player);
        PDC.set(player, Minigames.Keys.MINIGAME_KEY, this.uuid);
        initializePlayer(player);
    }

    public void removePlayer(Player player) {
        players.remove(player);
        PDC.remove(player, Minigames.Keys.MINIGAME_KEY);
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
        if (PDC.has(event.getPlayer(), Minigames.Keys.MINIGAME_KEY) && PDC.get(event.getPlayer(), Minigames.Keys.MINIGAME_KEY) == this.uuid) {
            reinitializePlayer(event.getPlayer());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        quitPlayer(event.getPlayer());
    }
}
