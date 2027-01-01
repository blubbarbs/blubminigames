package com.gmail.blubberalls.minigames;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class WorldWizard {
    private Plugin plugin;
    private World world = null;
    private Path worldPath;
    private String worldName;

    private static void copyWorldFolder(Path source, Path target) {
        try {
            Files.walk(source).forEach(srcPath -> {
                Path destPath = target.resolve(source.relativize(srcPath));

                Bukkit.getLogger().info("Copying " + srcPath + " to " + destPath);

                if (srcPath.getFileName().toString().equals("uid.dat"))
                    return;

                try {
                    if (Files.isDirectory(destPath))
                        Files.createDirectory(destPath);
                    else
                        Files.copy(srcPath, destPath, StandardCopyOption.REPLACE_EXISTING);
                }
                catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void deleteFolder(Path folder) {
        try {
            Bukkit.getLogger().info("Deleting " + folder);

            for (File f : folder.toFile().listFiles()) {
                if (f.isDirectory()) {
                    deleteFolder(f.toPath());
                }
                else
                    f.delete();
            }

            folder.toFile().delete();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void deleteWorld(World world) {
        World fallbackWorld = Bukkit.getWorlds().getFirst();
        for (Player player : world.getPlayers()) {
            player.teleport(fallbackWorld.getSpawnLocation());
        }
        Bukkit.getLogger().info("WORLD UNLOAD: " + Bukkit.unloadWorld(world, false));
        deleteFolder(world.getWorldFolder().toPath());
    }

    public WorldWizard(Plugin plugin, String worldRelPath, String worldName) {
        this.plugin = plugin;
        Path path = Path.of(plugin.getDataPath().toString(), worldRelPath);

        if (!path.toFile().exists())
            throw new RuntimeException(path + " does not exist");

        this.worldPath = path;
        this.worldName = worldName;
    }

    public World getWorld() {
        return world;
    }

    public void copyAsync(Runnable onFinish) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            if (!plugin.getDataFolder().exists()) {
                try {
                    Files.createDirectory(plugin.getDataFolder().toPath());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            copyWorldFolder(worldPath, Bukkit.getWorldContainer().toPath().resolve(worldName));
            Bukkit.getScheduler().runTask(plugin, () -> {
                WorldCreator worldCreator = new WorldCreator(worldName);
                Bukkit.getLogger().info("Copying world " + worldName);
                this.world = worldCreator.createWorld();
                Bukkit.getLogger().info("Created world " + worldName);
                if (onFinish != null)
                    onFinish.run();
            });
        });
    }

    public void copy() {
        if (!plugin.getDataFolder().exists()) {
            try {
                Files.createDirectory(plugin.getDataFolder().toPath());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        copyWorldFolder(worldPath, Bukkit.getWorldContainer().toPath().resolve(worldName));
        WorldCreator worldCreator = new WorldCreator(worldName);
        Bukkit.getLogger().info("Copying world " + worldName);
        this.world = worldCreator.createWorld();
        Bukkit.getLogger().info("Created world " + worldName);
    }

    public void delete() {
        deleteWorld(world);
    }
}
