package com.leontab.raredrops;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class RareDropsPlugin extends JavaPlugin implements Listener {

    private record Drop(double percent, ItemStack item) {
    }

    private final Map<EntityType, Drop> drops = new EnumMap<>(EntityType.class);

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("drops");
        for (String name : section == null ? Set.<String>of() : section.getKeys(false)) {
            String[] parts = String.valueOf(section.getString(name)).split(" ", 2);
            try {
                ItemStack item = parts.length == 2 ? Items.parse(this, parts[1]) : null;
                if (item != null) {
                    drops.put(EntityType.valueOf(name.toUpperCase(Locale.ROOT)),
                            new Drop(Double.parseDouble(parts[0]), item));
                }
            } catch (IllegalArgumentException e) {
                getLogger().warning("The drop of " + name + " in the config.yml is wrong.");
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static String name(String text) {
        return text.toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        Drop drop = drops.get(event.getEntityType());
        Player killer = event.getEntity().getKiller();
        if (drop == null || killer == null) {
            return;
        }
        int looting = killer.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.LOOT_BONUS_MOBS);
        if (ThreadLocalRandom.current().nextDouble(100) < drop.percent() * (1 + looting * 0.25)) {
            event.getDrops().add(drop.item().clone());
            getServer().broadcastMessage(ChatColor.LIGHT_PURPLE + killer.getName() + " got a rare drop: "
                    + ChatColor.WHITE + drop.item().getAmount() + " " + name(drop.item().getType().name()));
            killer.playSound(killer.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1.5f);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.LIGHT_PURPLE + "Rare drops:");
        drops.forEach((type, drop) -> sender.sendMessage(ChatColor.YELLOW + name(type.name()) + ": " + ChatColor.WHITE
                + drop.item().getAmount() + " " + name(drop.item().getType().name()) + ChatColor.GRAY + ", "
                + drop.percent() + "%"));
        return true;
    }
}
