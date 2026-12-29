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
    private String type;
    private String name;
    private UUID uuid = null;
    private ArrayList<Player> players = new ArrayList<>();
    private MinigameState state = null;

    protected Minigame(String sessionName, String type) {
        this.name = sessionName;
        this.type = type;
    }

    void register(UUID uuid) {
        this.uuid = uuid;
        this.state = MinigameState.LOBBY;
    }

    void deregister() {
        this.uuid = null;
    }

    public boolean isRegistered() {
        return uuid != null;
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

    public String getType() {
        return type;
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
        if (!isRegistered())
            return;

        players.add(player);
        PDC.set(player, Minigames.Keys.MINIGAME_KEY, this.uuid);
        initializePlayer(player);
    }

    public void removePlayer(Player player) {
        if (!isRegistered())
            return;

        players.remove(player);
        PDC.remove(player, Minigames.Keys.MINIGAME_KEY);
        deinitializePlayer(player);
    }

    public void broadcastMessage(String message) {
        for (Player player : players) {
            player.sendMessage(Component.text("[" + this.name + "] " + message));
        }
    }

    protected void initialize() {}
    protected void initializePlayer(Player player) {}
    protected void reinitializePlayer(Player player) {}
    protected void quitPlayer(Player player) {}
    protected void deinitializePlayer(Player player) {}
    protected void deinitialize() {}

    @EventHandler
    protected void onPlayerJoin(PlayerJoinEvent event) {
        if (PDC.has(event.getPlayer(), Minigames.Keys.MINIGAME_KEY) && PDC.get(event.getPlayer(), Minigames.Keys.MINIGAME_KEY) == this.uuid) {
            reinitializePlayer(event.getPlayer());
        }
    }

    @EventHandler
    protected void onPlayerQuit(PlayerQuitEvent event) {
        quitPlayer(event.getPlayer());
    }
}
