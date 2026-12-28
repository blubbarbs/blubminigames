package com.gmail.blubberalls.minigames;

import com.gmail.blubberalls.MobPilot.MobController;
import com.gmail.blubberalls.MobPilot.MobPilot;
import com.gmail.blubberalls.command.ArgumentTypes;
import com.gmail.blubberalls.command.Command;
import com.gmail.blubberalls.command.CommandLoader;
import com.gmail.blubberalls.ezpdc.PDC;
import com.gmail.blubberalls.minigames.command.SidebarTestCommand;
import com.gmail.blubberalls.minigames.command.TestCommand;
import com.gmail.blubberalls.minigames.command.customargtypes.MinigameArgumentType;
import com.gmail.blubberalls.minigames.mobhunt.MobHunt;
import com.jeff_media.morepersistentdatatypes.DataType;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class Minigames extends JavaPlugin implements Listener {
    private static Minigames instance;
    private static HashMap<UUID, Minigame> SESSIONS_BY_UUID = new HashMap<>();
    private static HashMap<String, Minigame> SESSIONS_BY_NAME = new HashMap<>();

    public static class Keys {
        public static PDC.Key<UUID> MINIGAME_KEY = new PDC.Key<>("minigame", DataType.UUID);
    }

    public static SimpleCommandExceptionType ERROR_NOT_PLAYING_MINIGAME = new SimpleCommandExceptionType(
            new LiteralMessage("Not currently playing any minigame!")
    );
    public static SimpleCommandExceptionType ERROR_ALREADY_PLAYING_MINIGAME = new SimpleCommandExceptionType(
            new LiteralMessage("Already playing a minigame!")
    );

    static void register(Minigame minigame) {
        if (SESSIONS_BY_UUID.containsKey(minigame.getUUID()))
            return;

        SESSIONS_BY_UUID.put(minigame.getUUID(), minigame);
        SESSIONS_BY_NAME.put(minigame.getName(), minigame);
    }

    static void deregister(Minigame minigame) {
        if (!SESSIONS_BY_UUID.containsKey(minigame.getUUID()))
            return;

        SESSIONS_BY_UUID.remove(minigame.getUUID());
        SESSIONS_BY_NAME.remove(minigame.getName());
    }

    public static Minigame getMinigame(UUID uuid) {
        return SESSIONS_BY_UUID.get(uuid);
    }

    public static Minigame getMinigame(String name) {
        return SESSIONS_BY_NAME.get(name);
    }

    public static Minigame getMinigame(Player player) {
        UUID minigameUUID = PDC.get(player, Keys.MINIGAME_KEY);

        if (minigameUUID == null)
            return null;

        return SESSIONS_BY_UUID.get(minigameUUID);
    }

    public static List<Minigame> getActiveSessions() {
        return SESSIONS_BY_UUID.values().stream().toList();
    }

    public static boolean isPlaying(Player player) {
        return getMinigame(player) != null;
    }

    @Override
    public void onEnable() {
        instance = this;
        Bukkit.getPluginManager().registerEvents(this, this);

        ArgumentTypes.registerType("minigame", (ConfigurationSection section) -> {
            String minigameType = section.getString("minigame_type", null);
            MinigameState minigameState = section.contains("minigame_state") ? MinigameState.valueOf(section.getString("minigame_state").toUpperCase(Locale.ROOT)) : null;

            return new MinigameArgumentType(minigameType, minigameState);
        });

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            CommandDispatcher<CommandSourceStack> dispatcher = event.registrar().getDispatcher();

            CommandLoader.registerCommand(dispatcher, this, "branchtest.arg1.arg2.branch1.player", new TestCommand());
            CommandLoader.registerCommand(dispatcher, this, "branchtest.arg1.arg2.branch2.number", new TestCommand());
            CommandLoader.buildCommands(dispatcher,  this);
        });

    }

    @Override
    public void onDisable() {

    }

    public static Minigames getInstance() {
        return instance;
    }

    @EventHandler
    public void onRightClickEntity(PlayerInteractEntityEvent event) {
        if (MobPilot.hasController(event.getPlayer()) || !(event.getRightClicked() instanceof Mob mob))
            return;

        MobController<?> controller = MobPilot.createController(mob);

        if (controller == null)
            return;

        controller.setPilot(event.getPlayer());
        event.setCancelled(true);
    }
}
