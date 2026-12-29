package com.leontab.playtime;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/** Counts minutes. A minute only counts when the player turned their head, so standing around gives nothing. */
public class PlaytimePlugin extends JavaPlugin implements Listener {

    private static final int SAVE_EVERY_MINUTES = 5;

    private final Map<UUID, Integer> minutes = new HashMap<>();
    private final Map<UUID, Location> lastLook = new HashMap<>();
    private int rewardEvery;
    private ItemStack reward;
    private int minutesSinceSave;
    private File dataFile;
    private boolean loaded; // Saving before that would delete everything in the file

    @Override
    public void onEnable() {
        loaded = false;
        saveDefaultConfig();
        rewardEvery = Math.max(0, getConfig().getInt("reward-every-minutes", 60));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 1"));
        dataFile = new File(getDataFolder(), "playtime.yml");
        YamlConfiguration data = read(dataFile);
        minutes.clear();
        for (String id : data.getKeys(false)) {
            minutes.put(UUID.fromString(id), data.getInt(id));
        }
        loaded = true;
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::countMinute, 1200, 1200);
    }

    @Override
    public void onDisable() {
        if (loaded) {
            save();
        }
    }

    private ItemStack parseReward(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = Integer.parseInt(parts[1]);
            if (material != null && material.isItem() && !material.isAir() && amount >= 1
                    && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Handled below
        }
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 1.");
        return new ItemStack(Material.DIAMOND);
    }

    int minutesOf(Player player) {
        return minutes.getOrDefault(player.getUniqueId(), 0);
    }

    private void countMinute() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Location now = player.getLocation();
            Location before = lastLook.put(player.getUniqueId(), now);
            if (before != null && before.getYaw() == now.getYaw() && before.getPitch() == now.getPitch()) {
                continue;
            }
            int total = minutes.merge(player.getUniqueId(), 1, Integer::sum);
            if (rewardEvery > 0 && total % rewardEvery == 0) {
                giveReward(player, total);
            }
        }
        if (++minutesSinceSave >= SAVE_EVERY_MINUTES) {
            minutesSinceSave = 0;
            save();
        }
    }

    private void giveReward(Player player, int total) {
        player.sendMessage(ChatColor.GOLD + "Thank you for playing " + format(total) + "! Here is a reward.");
        // Dead players lose what is in their inventory
        for (ItemStack rest : player.isDead() ? List.of(reward.clone())
                : player.getInventory().addItem(reward.clone()).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("top")) {
            List<Map.Entry<UUID, Integer>> top = minutes.entrySet().stream()
                    .sorted(Map.Entry.<UUID, Integer>comparingByValue().reversed()).limit(10).toList();
            sender.sendMessage(ChatColor.GOLD + "Longest playtime:");
            for (int i = 0; i < top.size(); i++) {
                sender.sendMessage(ChatColor.YELLOW + "" + (i + 1) + ". "
                        + Bukkit.getOfflinePlayer(top.get(i).getKey()).getName() + " " + format(top.get(i).getValue()));
            }
            return true;
        }
        if (args.length != 0) {
            return false;
        }
        if (sender instanceof Player player) {
            player.sendMessage(ChatColor.YELLOW + "You have played " + format(minutesOf(player)) + ".");
        } else {
            sender.sendMessage("Only players have a playtime. Use /playtime top.");
        }
        return true;
    }

    static String format(int minutes) {
        return minutes < 60 ? minutes + "m" : minutes / 60 + "h " + minutes % 60 + "m";
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastLook.remove(event.getPlayer().getUniqueId());
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        minutes.forEach((id, count) -> data.set(id.toString(), count));
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    /** A damaged file is kept under another name, because the next save would overwrite it. */
    private YamlConfiguration read(File file) {
        YamlConfiguration data = new YamlConfiguration();
        if (!file.exists()) {
            return data;
        }
        try {
            data.load(file);
        } catch (IOException e) {
            // The file may be fine, so nothing may overwrite it. This stops the plugin.
            throw new IllegalStateException("Could not read " + file, e);
        } catch (InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                throw new IllegalStateException("Could not read " + file + " and not rename it", e);
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        return data;
    }
}
