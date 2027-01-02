package com.leontab.autobackup;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class AutoBackupPlugin extends JavaPlugin {

    private static final DateTimeFormatter NAME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private static final String DIMENSIONS = "dimensions";

    private boolean running;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        long ticks = Math.max(0, getConfig().getLong("hours", 6)) * 72_000;
        if (ticks > 0) {
            getServer().getScheduler().runTaskTimer(this, () -> start(Bukkit.getConsoleSender()), ticks, ticks);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0) {
            return false;
        }
        if (running) {
            sender.sendMessage(ChatColor.RED + "A backup is already running.");
        } else {
            sender.sendMessage(ChatColor.YELLOW + "The backup starts.");
            start(sender);
        }
        return true;
    }

    private void start(CommandSender sender) {
        if (running) {
            return;
        }
        running = true;
        List<String> chosen = getConfig().getStringList("worlds");
        Map<String, Path> folders = new LinkedHashMap<>();
        List<World> paused = new ArrayList<>();
        for (World world : Bukkit.getWorlds()) {
            if (chosen.isEmpty() || chosen.contains(world.getName())) {
                world.save();
                addFolders(folders, world.getName(), world.getWorldFolder().toPath());
                if (world.isAutoSave()) {
                    // The files must not change while they are read
                    world.setAutoSave(false);
                    paused.add(world);
                }
            }
        }
        Path target = getDataFolder().toPath().resolve("backups");
        int keep = Math.max(1, getConfig().getInt("keep", 5));
        // Packing can take minutes and must not stop the server
        getServer().getScheduler().runTaskAsynchronously(this, () -> {
            String result;
            try {
                Files.createDirectories(target);
                Path file = target.resolve(LocalDateTime.now().format(NAME) + ".zip");
                pack(folders, file);
                deleteOld(target, keep);
                result = ChatColor.GREEN + "Backup " + file.getFileName() + " is ready ("
                        + Files.size(file) / 1_048_576 + " MB).";
            } catch (IOException | UncheckedIOException e) {
                result = ChatColor.RED + "The backup failed: " + e.getMessage();
            }
            String message = result;
            if (isEnabled()) {
                getServer().getScheduler().runTask(this, () -> {
                    paused.forEach(world -> world.setAutoSave(true));
                    running = false;
                    sender.sendMessage(message);
                });
            }
        });
    }

    /**
     * Since Minecraft 26.1 a world is in a folder like world/dimensions/minecraft/overworld. The level.dat and the
     * things of the players are still in the folder "world", so that one is saved as well.
     */
    static void addFolders(Map<String, Path> folders, String world, Path folder) {
        Path dimensions = folder.toAbsolutePath().normalize();
        while (dimensions != null && !dimensions.endsWith(DIMENSIONS)) {
            dimensions = dimensions.getParent();
        }
        if (dimensions == null || dimensions.getParent().getFileName() == null) {
            folders.put(world, folder);
            return;
        }
        Path all = dimensions.getParent();
        folders.put(all.getFileName().toString(), all);
        Path full = folder.toAbsolutePath().normalize();
        folders.put(all.getParent().relativize(full).toString().replace('\\', '/'), full);
    }

    /** Writes the folders into a zip file. It only gets its real name when it is complete. */
    static void pack(Map<String, Path> folders, Path file) throws IOException {
        Path unfinished = file.resolveSibling(file.getFileName() + ".part");
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(unfinished))) {
            for (Map.Entry<String, Path> folder : folders.entrySet()) {
                List<Path> files;
                Path dimensions = folder.getValue().resolve(DIMENSIONS);
                boolean isSplit = folders.values().stream().anyMatch(other -> other.startsWith(dimensions));
                try (Stream<Path> all = Files.walk(folder.getValue())) {
                    // The server locks the session.lock
                    files = all.filter(path -> Files.isRegularFile(path) && !(isSplit && path.startsWith(dimensions)))
                            .filter(path -> !path.getFileName().toString().equals("session.lock")).toList();
                }
                for (Path path : files) {
                    String name = folder.getValue().relativize(path).toString().replace('\\', '/');
                    zip.putNextEntry(new ZipEntry(folder.getKey() + "/" + name));
                    Files.copy(path, zip);
                    zip.closeEntry();
                }
            }
        } catch (IOException | UncheckedIOException e) {
            Files.deleteIfExists(unfinished); // Half a backup only needs space
            throw e;
        }
        Files.move(unfinished, file, StandardCopyOption.REPLACE_EXISTING);
    }

    static void deleteOld(Path folder, int keep) throws IOException {
        List<Path> backups;
        try (Stream<Path> all = Files.list(folder)) {
            backups = all.filter(path -> path.getFileName().toString().matches("[0-9_-]+\\.zip")).sorted().toList();
        }
        for (int i = 0; i < backups.size() - keep; i++) {
            Files.delete(backups.get(i));
        }
    }
}
