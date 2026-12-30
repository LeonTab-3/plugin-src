package com.leontab.fishbook;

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
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ThreadLocalRandom;

public class FishBookPlugin extends JavaPlugin implements Listener {

    /** The usual length in centimeters. */
    private static final Map<Material, Integer> LENGTHS = Map.of(Material.COD, 60, Material.SALMON, 80,
            Material.TROPICAL_FISH, 12, Material.PUFFERFISH, 25);

    private DataFile data; // "<uuid>.<FISH>" and "top.<FISH>.name|length"

    @Override
    public void onEnable() {
        data = new DataFile(this, "fish.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH && event.getCaught() instanceof Item item
                && LENGTHS.containsKey(item.getItemStack().getType())) {
            Material fish = item.getItemStack().getType();
            // Most fish are average, some are really big
            double size = 1 + ThreadLocalRandom.current().nextGaussian() * 0.25;
            remember(event.getPlayer(), fish, Math.max(1, (int) Math.round(LENGTHS.get(fish) * Math.max(0.2, size))));
        }
    }

    private static String nameOf(Material fish) {
        return fish.getKey().getKey().replace('_', ' ');
    }

    void remember(Player player, Material fish, int length) {
        String own = player.getUniqueId() + "." + fish.name();
        String top = "top." + fish.name();
        boolean isOwnBest = length > data.yaml.getInt(own);
        boolean isTop = length > data.yaml.getInt(top + ".length");
        player.sendMessage(ChatColor.AQUA + "A " + nameOf(fish) + " with " + length + " cm"
                + (isOwnBest ? ChatColor.GREEN + " (your longest!)" : ""));
        if (isOwnBest) {
            data.yaml.set(own, length);
        }
        if (isTop) {
            data.yaml.set(top + ".name", player.getName());
            data.yaml.set(top + ".length", length);
            Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " caught the longest " + nameOf(fish)
                    + " of the server: " + length + " cm!");
        }
        if (isOwnBest || isTop) {
            data.save();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        boolean isTop = args.length == 1 && args[0].equalsIgnoreCase("top");
        if (!isTop && args.length > 0) {
            return false;
        }
        if (!isTop && !(sender instanceof Player)) {
            sender.sendMessage("Only players have an album.");
            return true;
        }
        sender.sendMessage(ChatColor.GOLD + (isTop ? "The longest fish of the server:" : "Your longest fish:"));
        new TreeSet<>(LENGTHS.keySet()).forEach(fish -> {
            int length = data.yaml.getInt(isTop ? "top." + fish.name() + ".length"
                    : ((Player) sender).getUniqueId() + "." + fish.name());
            sender.sendMessage(ChatColor.YELLOW + nameOf(fish) + ": " + ChatColor.WHITE + (length == 0
                    ? "not caught yet"
                    : length + " cm" + (isTop ? " by " + data.yaml.getString("top." + fish.name() + ".name") : "")));
        });
        return true;
    }
}
