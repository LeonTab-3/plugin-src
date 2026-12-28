package com.leontab.stats;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

/** The server counts most things by itself. Only all blocks together are counted here. */
public class StatsPlugin extends JavaPlugin implements Listener {

    private static class StatsMenu implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private NamespacedKey brokenKey;
    private NamespacedKey placedKey;

    @Override
    public void onEnable() {
        brokenKey = new NamespacedKey(this, "broken");
        placedKey = new NamespacedKey(this, "placed");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        // Without the plugin nothing would stop players from taking the items out of the menu
        for (Player player : Bukkit.getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (top != null && top.getHolder() instanceof StatsMenu) {
                player.closeInventory();
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player viewer)) {
            sender.sendMessage("Only players can open the menu.");
            return true;
        }
        if (args.length > 1) {
            return false;
        }
        Player target = args.length == 0 ? viewer : Bukkit.getPlayerExact(args[0]);
        if (target == null || !viewer.canSee(target)) {
            viewer.sendMessage(ChatColor.RED + args[0] + " is not online.");
            return true;
        }
        viewer.openInventory(createMenu(target));
        return true;
    }

    private Inventory createMenu(Player player) {
        StatsMenu menu = new StatsMenu();
        menu.inventory = Bukkit.createInventory(menu, 9, "Stats of " + player.getName());
        int kills = player.getStatistic(Statistic.PLAYER_KILLS);
        int deaths = player.getStatistic(Statistic.DEATHS);
        int meters = (player.getStatistic(Statistic.WALK_ONE_CM) + player.getStatistic(Statistic.SPRINT_ONE_CM)) / 100;
        int hours = player.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20 / 60 / 60; // Counts ticks
        // Without a death, every kill counts fully
        String ratio = String.format(Locale.ROOT, "%.2f", (double) kills / Math.max(1, deaths));
        menu.inventory.addItem(
                icon(Material.DIAMOND_SWORD, "Player kills", String.valueOf(kills)),
                icon(Material.SKELETON_SKULL, "Deaths", String.valueOf(deaths)),
                icon(Material.GOLDEN_SWORD, "Kills per death", ratio),
                icon(Material.ZOMBIE_HEAD, "Monster and animal kills",
                        String.valueOf(player.getStatistic(Statistic.MOB_KILLS))),
                icon(Material.IRON_PICKAXE, "Blocks broken", String.valueOf(count(player, brokenKey))),
                icon(Material.BRICKS, "Blocks placed", String.valueOf(count(player, placedKey))),
                icon(Material.LEATHER_BOOTS, "Walked", meters + " blocks"),
                icon(Material.CLOCK, "Played", hours + (hours == 1 ? " hour" : " hours")));
        return menu.inventory;
    }

    private static ItemStack icon(Material material, String name, String value) {
        ItemStack icon = new ItemStack(material);
        ItemMeta meta = icon.getItemMeta();
        meta.setDisplayName(ChatColor.YELLOW + name + ": " + ChatColor.WHITE + value);
        icon.setItemMeta(meta);
        return icon;
    }

    private static int count(Player player, NamespacedKey key) {
        return player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    private static void increase(Player player, NamespacedKey key) {
        player.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, count(player, key) + 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        increase(event.getPlayer(), brokenKey);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        increase(event.getPlayer(), placedKey);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof StatsMenu) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof StatsMenu) {
            event.setCancelled(true);
        }
    }
}
