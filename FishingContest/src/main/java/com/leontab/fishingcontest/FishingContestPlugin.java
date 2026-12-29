package com.leontab.fishingcontest;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class FishingContestPlugin extends JavaPlugin implements Listener {

    private record Catch(String player, int grams) {
    }

    // The heaviest fish of every player
    private final Map<UUID, Catch> best = new HashMap<>();
    private ItemStack reward;
    private int minutes;
    private BukkitTask endTask; // null = no contest

    @Override
    public void onEnable() {
        saveDefaultConfig();
        minutes = Math.max(1, Math.min(1440, getConfig().getInt("minutes", 10)));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
        getServer().getPluginManager().registerEvents(this, this);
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
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 5.");
        return new ItemStack(Material.DIAMOND, 5);
    }

    boolean isRunning() {
        return endTask != null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            showBest(sender);
            return true;
        }
        boolean start = args[0].equalsIgnoreCase("start");
        if (args.length != 1 || !start && !args[0].equalsIgnoreCase("stop")) {
            return false;
        }
        if (!sender.hasPermission("fishingcontest.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start == isRunning()) {
            sender.sendMessage(ChatColor.RED + (start ? "There already is a contest." : "There is no contest."));
        } else if (start) {
            best.clear();
            endTask = getServer().getScheduler().runTaskLater(this, () -> finish(), minutes * 60 * 20L);
            Bukkit.broadcastMessage(ChatColor.AQUA + "Fishing contest! Catch the heaviest fish in the next " + minutes
                    + (minutes == 1 ? " minute." : " minutes."));
        } else {
            endTask.cancel();
            endTask = null;
            Bukkit.broadcastMessage(ChatColor.YELLOW + "The fishing contest was stopped.");
        }
        return true;
    }

    private List<Map.Entry<UUID, Catch>> ranking() {
        return best.entrySet().stream()
                .sorted((one, two) -> Integer.compare(two.getValue().grams(), one.getValue().grams())).toList();
    }

    private void showBest(CommandSender sender) {
        if (!isRunning()) {
            sender.sendMessage(ChatColor.RED + "There is no contest.");
            return;
        }
        if (best.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "Nobody has caught a fish yet.");
            return;
        }
        List<Map.Entry<UUID, Catch>> ranking = ranking();
        for (int i = 0; i < Math.min(5, ranking.size()); i++) {
            Catch fish = ranking.get(i).getValue();
            sender.sendMessage(ChatColor.AQUA + "" + (i + 1) + ". " + fish.player() + ": " + kilos(fish.grams()));
        }
    }

    private static String kilos(int grams) {
        return String.format(Locale.ROOT, "%.2f kg", grams / 1000.0);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (!isRunning() || event.getState() != PlayerFishEvent.State.CAUGHT_FISH
                || !(event.getCaught() instanceof Item item)) {
            return;
        }
        int maxGrams = switch (item.getItemStack().getType()) {
            case COD -> 12000;
            case SALMON -> 15000;
            case PUFFERFISH -> 9000;
            case TROPICAL_FISH -> 5000;
            default -> 0; // Treasure and junk
        };
        if (maxGrams > 0) {
            weigh(event.getPlayer(), ThreadLocalRandom.current().nextInt(100, maxGrams + 1));
        }
    }

    void weigh(Player player, int grams) {
        Catch before = best.get(player.getUniqueId());
        if (before != null && before.grams() >= grams) {
            player.sendMessage(ChatColor.GRAY + "This fish weighs " + kilos(grams) + ". Your best one weighs "
                    + kilos(before.grams()) + ".");
            return;
        }
        boolean leading = best.values().stream().allMatch(fish -> fish.grams() < grams);
        best.put(player.getUniqueId(), new Catch(player.getName(), grams));
        if (leading) {
            Bukkit.broadcastMessage(ChatColor.AQUA + player.getName() + " leads with a fish of " + kilos(grams) + "!");
        } else {
            player.sendMessage(ChatColor.GREEN + "Your best fish now weighs " + kilos(grams) + ".");
        }
    }

    private void finish() {
        endTask = null;
        // The best player who still is here
        for (Map.Entry<UUID, Catch> entry : ranking()) {
            Player winner = Bukkit.getPlayer(entry.getKey());
            if (winner != null) {
                Bukkit.broadcastMessage(ChatColor.AQUA + winner.getName() + " won the fishing contest with "
                        + kilos(entry.getValue().grams()) + "!");
                // Dead players lose what is in their inventory
                for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                        : winner.getInventory().addItem(reward.clone()).values()) {
                    winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
                }
                return;
            }
        }
        Bukkit.broadcastMessage(ChatColor.YELLOW + "The fishing contest is over. Nobody won.");
    }
}
