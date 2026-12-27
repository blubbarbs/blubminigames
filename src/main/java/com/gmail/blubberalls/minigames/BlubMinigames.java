package com.gmail.blubberalls.minigames;

import com.gmail.blubberalls.MobPilot.MobController;
import com.gmail.blubberalls.MobPilot.MobPilot;
import com.gmail.blubberalls.command.CommandLoader;
import com.gmail.blubberalls.minigames.command.TestCommand;
import com.gmail.blubberalls.minigames.mobhunt.MobHunt;
import com.mojang.brigadier.CommandDispatcher;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.entity.Mob;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class BlubMinigames extends JavaPlugin implements Listener {
    private static BlubMinigames instance;

    @Override
    public void onEnable() {
        instance = this;
        Bukkit.getPluginManager().registerEvents(this, this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            CommandDispatcher<CommandSourceStack> dispatcher = event.registrar().getDispatcher();

            CommandLoader.loadCommands(event.registrar().getDispatcher(),  this);
            MobHunt.buildCommands(event.registrar().getDispatcher());
            CommandLoader.registerCommand(dispatcher, this, "blob.test", new TestCommand());
        });

    }

    @Override
    public void onDisable() {

    }

    public static BlubMinigames getInstance() {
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
