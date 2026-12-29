package com.leontab.xpbottles;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ExpBottleEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class XpBottlesPlugin extends JavaPlugin implements Listener {

    private static final int MAX_LEVELS = 1000;

    private NamespacedKey key; // How many points are in a bottle

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "points");
        getServer().getPluginManager().registerEvents(this, this);
    }

    ItemStack createBottle(int points, int levels) {
        ItemStack bottle = new ItemStack(Material.EXPERIENCE_BOTTLE);
        ItemMeta meta = bottle.getItemMeta();
        meta.setDisplayName(ChatColor.GREEN + "Bottled Experience");
        meta.setLore(List.of(ChatColor.GRAY + "" + points + " points from " + levels
                + (levels == 1 ? " level" : " levels")));
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, points);
        bottle.setItemMeta(meta);
        return bottle;
    }

    /** The points in a bottle of this plugin, or null for all other items. */
    Integer pointsIn(ItemStack bottle) {
        return bottle.hasItemMeta()
                ? bottle.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.INTEGER) : null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have experience.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        int levels;
        try {
            levels = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            levels = 0;
        }
        if (levels < 1 || levels > MAX_LEVELS) {
            player.sendMessage(ChatColor.RED + args[0] + " is not a valid number of levels.");
        } else if (levels > player.getLevel()) {
            player.sendMessage(ChatColor.RED + "You only have " + player.getLevel()
                    + (player.getLevel() == 1 ? " level." : " levels."));
        } else if (!player.getInventory().removeItem(new ItemStack(Material.GLASS_BOTTLE)).isEmpty()) {
            player.sendMessage(ChatColor.RED + "You need an empty glass bottle.");
        } else {
            fill(player, levels);
        }
        return true;
    }

    private void fill(Player player, int levels) {
        int level = player.getLevel();
        // The progress towards the next level stays with the player
        int points = Experience.pointsAt(level) - Experience.pointsAt(level - levels);
        Experience.setPoints(player, Experience.pointsOf(player) - points);
        player.getInventory().addItem(createBottle(points, levels)).values()
                .forEach(rest -> player.getWorld().dropItem(player.getLocation(), rest));
        player.playSound(player.getLocation(), Sound.ITEM_BOTTLE_FILL, 1, 1);
        player.sendMessage(ChatColor.GREEN + "You put " + points + " points into a bottle. Throw it to get them back.");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onSmash(ExpBottleEvent event) {
        Integer points = pointsIn(event.getEntity().getItem());
        if (points != null) {
            event.setExperience(points);
        }
    }
}
