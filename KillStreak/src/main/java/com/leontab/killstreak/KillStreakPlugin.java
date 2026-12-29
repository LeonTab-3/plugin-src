package com.leontab.killstreak;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class KillStreakPlugin extends JavaPlugin implements Listener {

    private static final int TOP_SIZE = 10;

    private static class Stats {
        String name;
        int current;
        int best;
    }

    private record Milestone(String message, ItemStack reward) {
    }

    private record KillPair(UUID killer, UUID victim) {
    }

    private final Map<UUID, Stats> stats = new HashMap<>();
    private final Map<Integer, Milestone> milestones = new HashMap<>();
    private final Map<KillPair, Long> lastKills = new HashMap<>();
    private long sameVictimMillis;
    private int announceEndedFrom;
    private File dataFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        sameVictimMillis = Math.max(0, getConfig().getLong("same-victim-minutes", 5)) * 60_000;
        announceEndedFrom = Math.max(1, getConfig().getInt("announce-ended-from", 3));
        loadMilestones();

        dataFile = new File(getDataFolder(), "streaks.yml");
        loadStats();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer != null && killer.equals(victim)) {
            killer = null;
        }

        endStreak(victim, killer);
        if (killer != null && countsAsKill(killer, victim)) {
            addKill(killer);
        }
        saveStats();
    }

    private void endStreak(Player victim, Player killer) {
        Stats victimStats = stats.get(victim.getUniqueId());
        if (victimStats == null) {
            return;
        }
        if (killer != null && victimStats.current >= announceEndedFrom) {
            Bukkit.broadcastMessage(ChatColor.YELLOW + killer.getName() + ChatColor.GRAY + " ended the streak of "
                    + ChatColor.YELLOW + victim.getName() + ChatColor.GRAY + " (" + victimStats.current + " kills)");
        }
        victimStats.current = 0;
    }

    // Stops two friends from killing each other over and over for the rewards
    private boolean countsAsKill(Player killer, Player victim) {
        long now = System.currentTimeMillis();
        lastKills.values().removeIf(time -> now - time >= sameVictimMillis);
        KillPair pair = new KillPair(killer.getUniqueId(), victim.getUniqueId());
        if (lastKills.containsKey(pair)) {
            return false;
        }
        lastKills.put(pair, now);
        return true;
    }

    private void addKill(Player killer) {
        Stats killerStats = stats.computeIfAbsent(killer.getUniqueId(), id -> new Stats());
        killerStats.name = killer.getName();
        killerStats.current++;
        killerStats.best = Math.max(killerStats.best, killerStats.current);

        Milestone milestone = milestones.get(killerStats.current);
        if (milestone == null) {
            return;
        }
        if (!milestone.message().isEmpty()) {
            Bukkit.broadcastMessage(milestone.message().replace("%player%", killer.getName()));
        }
        if (milestone.reward() != null) {
            // Whatever does not fit into the inventory falls on the ground. Dead players lose what is in it.
            for (ItemStack rest : killer.isDead() ? List.of(milestone.reward().clone())
                    : killer.getInventory().addItem(milestone.reward().clone()).values()) {
                killer.getWorld().dropItemNaturally(killer.getLocation(), rest);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("top")) {
            showTop(sender);
            return true;
        }
        if (args.length != 0) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have a kill streak. Try /killstreak top.");
            return true;
        }
        Stats own = stats.getOrDefault(player.getUniqueId(), new Stats());
        player.sendMessage(ChatColor.GRAY + "Your streak: " + ChatColor.YELLOW + own.current
                + ChatColor.GRAY + ", your best: " + ChatColor.YELLOW + own.best);
        return true;
    }

    private void showTop(CommandSender sender) {
        List<Stats> sorted = new ArrayList<>(stats.values());
        sorted.sort((a, b) -> Integer.compare(b.best, a.best));
        if (sorted.isEmpty()) {
            sender.sendMessage(ChatColor.GRAY + "Nobody has a streak yet.");
            return;
        }
        sender.sendMessage(ChatColor.YELLOW + "Best streaks:");
        for (int i = 0; i < Math.min(TOP_SIZE, sorted.size()); i++) {
            sender.sendMessage(ChatColor.GRAY + "" + (i + 1) + ". " + ChatColor.YELLOW + sorted.get(i).name
                    + ChatColor.GRAY + ": " + sorted.get(i).best);
        }
    }

    private void loadMilestones() {
        ConfigurationSection all = getConfig().getConfigurationSection("milestones");
        if (all == null) {
            return;
        }
        for (String key : all.getKeys(false)) {
            try {
                String message = ChatColor.translateAlternateColorCodes('&', all.getString(key + ".message", ""));
                milestones.put(Integer.parseInt(key), new Milestone(message, parseItem(all.getString(key + ".reward"))));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Milestone " + key + " in the config.yml is wrong: " + e.getMessage());
            }
        }
    }

    /** Reads an item such as "DIAMOND 10". */
    private static ItemStack parseItem(String text) {
        if (text == null) {
            return null;
        }
        String[] parts = text.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (material == null || material.isAir() || !material.isItem()) {
            throw new IllegalArgumentException("unknown item " + parts[0]);
        }
        return new ItemStack(material, parts.length > 1 ? Integer.parseInt(parts[1]) : 1);
    }

    private void loadStats() {
        ConfigurationSection all = read(dataFile).getConfigurationSection("players");
        if (all == null) {
            return;
        }
        for (String id : all.getKeys(false)) {
            Stats loaded = new Stats();
            loaded.name = all.getString(id + ".name");
            loaded.current = all.getInt(id + ".current");
            loaded.best = all.getInt(id + ".best");
            stats.put(UUID.fromString(id), loaded);
        }
    }

    private void saveStats() {
        YamlConfiguration data = new YamlConfiguration();
        stats.forEach((id, player) -> {
            data.set("players." + id + ".name", player.name);
            data.set("players." + id + ".current", player.current);
            data.set("players." + id + ".best", player.best);
        });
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
