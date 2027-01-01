package com.gmail.blubberalls.minigames;

import com.gmail.blubberalls.MobPilot.MobController;
import com.gmail.blubberalls.MobPilot.MobPilot;
import com.gmail.blubberalls.command.CommandLoader;
import com.gmail.blubberalls.ezpdc.PDC;
import com.gmail.blubberalls.ezsidebar.Sidebar;
import com.gmail.blubberalls.minigames.command.customargtypes.MinigameArgumentType;
import com.gmail.blubberalls.minigames.mobhunt.MobHunt;
import com.jeff_media.morepersistentdatatypes.DataType;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class Minigames extends JavaPlugin implements Listener {
    private static Minigames instance;
    private static HashMap<UUID, Minigame> SESSIONS_BY_UUID = new HashMap<>();
    private static HashMap<String, Minigame> SESSIONS_BY_NAME = new HashMap<>();
    private static Sidebar SIDEBAR = new Sidebar();

    public static class Keys {
        public static PDC.Key<UUID> MINIGAME_KEY = new PDC.Key<>("minigame", DataType.UUID);
    }

    public static SimpleCommandExceptionType ERROR_NOT_PLAYING_MINIGAME = new SimpleCommandExceptionType(
            new LiteralMessage("Not currently playing any minigame!")
    );
    public static SimpleCommandExceptionType ERROR_ALREADY_PLAYING_MINIGAME = new SimpleCommandExceptionType(
            new LiteralMessage("Already playing a minigame!")
    );

    public static boolean register(Minigame minigame) {
        if (SESSIONS_BY_UUID.containsKey(minigame.getUUID()) || SESSIONS_BY_NAME.containsKey(minigame.getName()))
            return false;

        UUID uuid = UUID.randomUUID();

        minigame.register(uuid);
        SESSIONS_BY_UUID.put(minigame.getUUID(), minigame);
        SESSIONS_BY_NAME.put(minigame.getName(), minigame);
        return true;
    }

    public static void deregister(Minigame minigame) {
        if (!SESSIONS_BY_UUID.containsKey(minigame.getUUID()))
            return;

        minigame.deregister();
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

        CommandLoader.registerArgumentType(this, "minigame", (ConfigurationSection section) -> {
            String minigameType = section.getString("minigame_type", null);
            MinigameState minigameState = section.contains("minigame_state") ? MinigameState.valueOf(section.getString("minigame_state").toUpperCase(Locale.ROOT)) : null;

            return new MinigameArgumentType(minigameType, minigameState);
        });

        MobHunt.registerCommands();

        CommandLoader.getCommand(this, "sidebar.join").setExecutor((sender, command, args) -> {
            SIDEBAR.addPlayer((Player) sender);
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar.leave").setExecutor((sender, command, args) -> {
            SIDEBAR.removePlayer((Player) sender);
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar.clear").setExecutor((sender, command, args) -> {
            SIDEBAR.clear();
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar.edit.title.title").setExecutor((sender, command, args) -> {
            SIDEBAR.updateTitle(Component.text(args.getString("title")));
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar.edit.title.component").setExecutor((sender, command, args) -> {
            SIDEBAR.updateTitle(args.getComponent("component"));
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar-edit-display").setExecutor((sender, command, args) -> {
            SIDEBAR.setVisible(args.getBoolean("display_score"));
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar-add-line").setExecutor((sender, command, args) -> {
            SIDEBAR.addLine(Component.text(args.getString("text")));
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar-delete-line").setExecutor((sender, command, args) -> {
            SIDEBAR.deleteLine(args.getInt("line") - 1);
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar-edit-line-text").setExecutor((sender, command, args) -> {
            SIDEBAR.updateLine(args.getInt("line") - 1, Component.text(args.getString("text")));
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar-edit-line-text-component").setExecutor((sender, command, args) -> {
            SIDEBAR.updateLine(args.getInt("line") - 1, args.getComponent("component"));
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar-edit-line-score").setExecutor((sender, command, args) -> {
            SIDEBAR.updateScore(args.getInt("line") - 1, Component.text(args.getString("text")));
            return 1;
        });
        CommandLoader.getCommand(this, "sidebar-edit-line-score-component").setExecutor((sender, command, args) -> {
            SIDEBAR.updateScore(args.getInt("line") - 1, args.getComponent("component"));
            return 1;
        });

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            CommandDispatcher<CommandSourceStack> dispatcher = event.registrar().getDispatcher();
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

    @EventHandler
    public void onPreDisable(PluginDisableEvent event) {
        if (event.getPlugin() != this)
            return;

        for (Minigame minigame : SESSIONS_BY_UUID.values())
            minigame.end();
    }
}
