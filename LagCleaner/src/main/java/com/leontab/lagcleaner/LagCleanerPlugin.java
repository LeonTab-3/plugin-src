package com.leontab.lagcleaner;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Items with a name, with enchantments or of a dead player's last minute stay. */
public class LagCleanerPlugin extends JavaPlugin {

    private static final int WARNING_SECONDS = 30;
    private static final int YOUNG_TICKS = 1200;

    private final Set<Material> keep = new HashSet<>();
    private int minimum;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        minimum = Math.max(1, getConfig().getInt("minimum", 150));
        for (String name : getConfig().getStringList("keep")) {
            Material material = Material.matchMaterial(name);
            if (material == null) {
                getLogger().warning("The item \"" + name + "\" in the config.yml does not exist.");
            } else {
                keep.add(material);
            }
        }
        long ticks = Math.max(1, getConfig().getLong("minutes", 15)) * 1200;
        getServer().getScheduler().runTaskTimer(this, this::announce, ticks, ticks);
    }

    private List<Item> findItems() {
        List<Item> found = new ArrayList<>();
        for (World world : Bukkit.getWorlds()) {
            for (Item item : world.getEntitiesByClass(Item.class)) {
                if (isRubbish(item)) {
                    found.add(item);
                }
            }
        }
        return found;
    }

    boolean isRubbish(Item item) {
        ItemStack stack = item.getItemStack();
        ItemMeta meta = stack.getItemMeta();
        return !keep.contains(stack.getType()) && (meta == null || !meta.hasDisplayName() && !meta.hasEnchants());
    }

    private void announce() {
        if (findItems().size() < minimum) {
            return;
        }
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Items on the ground disappear in " + WARNING_SECONDS + " seconds.");
        getServer().getScheduler().runTaskLater(this, () -> {
            int amount = clean(false);
            Bukkit.broadcastMessage(ChatColor.YELLOW + "" + amount + " piles of items were removed.");
        }, WARNING_SECONDS * 20L);
    }

    /** Without "all" the items of the last minute stay, so nobody loses everything right after a death. */
    private int clean(boolean all) {
        int amount = 0;
        for (Item item : findItems()) {
            if (all || item.getTicksLived() > YOUNG_TICKS) {
                item.remove();
                amount++;
            }
        }
        return amount;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0) {
            return false;
        }
        sender.sendMessage(ChatColor.GREEN + "" + clean(true) + " piles of items were removed.");
        return true;
    }
}
