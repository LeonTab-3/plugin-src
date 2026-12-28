package com.leontab.kits;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class KitsPlugin extends JavaPlugin {

    record Kit(String name, Duration cooldown, boolean restricted, List<ItemStack> items) {
    }

    private final Map<String, Kit> kits = new TreeMap<>();
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("kits");
        if (section == null) {
            getLogger().warning("There are no kits in the config.yml.");
            return;
        }
        for (String name : section.getKeys(false)) {
            ConfigurationSection kit = section.getConfigurationSection(name);
            if (kit == null || !name.matches("[a-z0-9_-]+")) {
                getLogger().warning("The kit \"" + name + "\" in the config.yml is wrong and does not work.");
                continue;
            }
            List<ItemStack> items = new ArrayList<>();
            for (String line : kit.getStringList("items")) {
                ItemStack item = parseItem(line);
                if (item == null) {
                    getLogger().warning("The item \"" + line + "\" of the kit " + name + " is wrong.");
                } else {
                    items.add(item);
                }
            }
            Duration cooldown = Duration.ofMinutes(Math.round(Math.max(0, kit.getDouble("cooldown-hours", 24)) * 60));
            kits.put(name, new Kit(name, cooldown, kit.getBoolean("restricted"), items));
        }
    }

    /** Reads a line such as "DIAMOND 4". Returns null when it is wrong. */
    private static ItemStack parseItem(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (parts.length != 2 || material == null || material.isAir() || !material.isItem()) {
            return null;
        }
        try {
            int amount = Integer.parseInt(parts[1]);
            return amount >= 1 && amount <= material.getMaxStackSize() ? new ItemStack(material, amount) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean mayUse(Player player, Kit kit) {
        // Ops have every permission that is not registered in the plugin.yml
        return !kit.restricted() || player.hasPermission("kits." + kit.name());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can get kits.");
            return true;
        }
        if (args.length > 1) {
            return false;
        }
        if (args.length == 0) {
            showKits(player);
            return true;
        }
        Kit kit = kits.get(args[0].toLowerCase(Locale.ROOT));
        if (kit == null || !mayUse(player, kit)) {
            player.sendMessage(ChatColor.RED + "There is no kit called " + args[0] + " for you.");
            return true;
        }
        Duration wait = remaining(player, kit);
        if (!wait.isZero()) {
            player.sendMessage(ChatColor.RED + "You can get this kit again in " + format(wait) + ".");
            return true;
        }
        give(player, kit);
        return true;
    }

    private void showKits(Player player) {
        player.sendMessage(ChatColor.GOLD + "Kits:");
        for (Kit kit : kits.values()) {
            if (mayUse(player, kit)) {
                Duration wait = remaining(player, kit);
                player.sendMessage(ChatColor.YELLOW + "/kit " + kit.name() + ChatColor.GRAY
                        + (wait.isZero() ? " (ready)" : " (in " + format(wait) + ")"));
            }
        }
    }

    private NamespacedKey keyOf(Kit kit) {
        return new NamespacedKey(this, "last-" + kit.name());
    }

    private Duration remaining(Player player, Kit kit) {
        Long last = player.getPersistentDataContainer().get(keyOf(kit), PersistentDataType.LONG);
        if (last == null || player.hasPermission("kits.nocooldown")) {
            return Duration.ZERO;
        }
        Duration left = kit.cooldown().minusMillis(clock.millis() - last);
        return left.isNegative() ? Duration.ZERO : left;
    }

    private void give(Player player, Kit kit) {
        player.getPersistentDataContainer().set(keyOf(kit), PersistentDataType.LONG, clock.millis());
        for (ItemStack item : kit.items()) {
            // Whatever does not fit into the inventory falls on the ground
            for (ItemStack rest : player.getInventory().addItem(item.clone()).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
        player.sendMessage(ChatColor.GREEN + "You got the kit " + kit.name() + ".");
    }

    static String format(Duration duration) {
        long minutes = (duration.toSeconds() + 59) / 60; // Rounded up, so it never says 0 minutes
        return minutes < 60 ? minutes + "m" : minutes / 60 + "h " + minutes % 60 + "m";
    }
}
