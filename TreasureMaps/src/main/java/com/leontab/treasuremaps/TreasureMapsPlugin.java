package com.leontab.treasuremaps;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TreasureMapsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "place");
        getServer().getPluginManager().registerEvents(this, this);
    }

    ItemStack map(Location from) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int nearest = Math.max(0, getConfig().getInt("nearest", 100));
        int farthest = Math.max(nearest + 1, getConfig().getInt("farthest", 400));
        double angle = random.nextDouble(Math.PI * 2);
        double distance = random.nextDouble(nearest, farthest);
        int x = from.getBlockX() + (int) (Math.cos(angle) * distance);
        int z = from.getBlockZ() + (int) (Math.sin(angle) * distance);
        ItemStack map = Items.named(Material.PAPER, ChatColor.GOLD + "Treasure map",
                ChatColor.GRAY + "Right-click to read it", ChatColor.GRAY + "Dig at the red cross");
        ItemMeta meta = map.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING,
                from.getWorld().getName() + ";" + x + ";" + z);
        map.setItemMeta(meta);
        return map;
    }

    /** Returns the place at height 0, or null if this is no map. */
    Location placeOf(ItemStack item) {
        String text = item == null || item.getType() != Material.PAPER || !item.hasItemMeta() ? null
                : item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (text == null) {
            return null;
        }
        String[] parts = text.split(";");
        World world = getServer().getWorld(parts[0]);
        return world == null ? null : new Location(world, Integer.parseInt(parts[1]), 0, Integer.parseInt(parts[2]));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player = args.length == 1 ? Bukkit.getPlayerExact(args[0]) : sender instanceof Player self ? self : null;
        if (player == null) {
            sender.sendMessage(ChatColor.RED + "Name a player who is online.");
        } else {
            Items.give(player, map(player.getLocation()));
            sender.sendMessage(ChatColor.GREEN + player.getName() + " got a treasure map.");
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH && event.getCaught() instanceof Item item
                && ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("fishing", 4)) {
            item.setItemStack(map(event.getPlayer().getLocation()));
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Zombie && event.getEntity().getKiller() != null
                && ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("zombies", 1)) {
            event.getDrops().add(map(event.getEntity().getLocation()));
        }
    }

    @EventHandler
    public void onRead(PlayerInteractEvent event) {
        Location place = event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK
                ? placeOf(event.getItem()) : null;
        if (place == null) {
            return;
        }
        Player player = event.getPlayer();
        event.setCancelled(true);
        if (!player.getWorld().equals(place.getWorld())) {
            player.sendMessage(ChatColor.RED + "This map shows another world.");
            return;
        }
        double x = place.getX() + 0.5 - player.getLocation().getX();
        double z = place.getZ() + 0.5 - player.getLocation().getZ();
        long distance = Math.round(Math.hypot(x, z));
        String[] names = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};
        int direction = (int) Math.floorMod(Math.round(Math.toDegrees(Math.atan2(-x, z)) / 45), 8L);
        player.sendMessage(ChatColor.GOLD + (distance < 3 ? "The treasure is under your feet!"
                : "The treasure lies " + distance + " blocks to the " + names[direction] + "."));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDig(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
            ItemStack item = player.getInventory().getItem(slot);
            Location place = placeOf(item);
            if (place != null && place.getWorld().equals(block.getWorld())
                    && Math.abs(block.getX() - place.getBlockX()) <= 1
                    && Math.abs(block.getZ() - place.getBlockZ()) <= 1) {
                // By its slot, because removeItem does not look into the other hand
                ItemStack rest = item.clone();
                rest.setAmount(item.getAmount() - 1);
                player.getInventory().setItem(slot, rest.getAmount() > 0 ? rest : null);
                open(player, block);
                return;
            }
        }
    }

    private void open(Player player, Block block) {
        List<String> loot = new ArrayList<>(getConfig().getStringList("loot"));
        Collections.shuffle(loot);
        for (String text : loot.subList(0, Math.min(loot.size(), Math.max(1, getConfig().getInt("pieces", 3))))) {
            ItemStack item = Items.parse(this, text);
            if (item != null) {
                block.getWorld().dropItemNaturally(block.getLocation(), item);
            }
        }
        getServer().broadcastMessage(ChatColor.GOLD + player.getName() + " has found a treasure!");
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
    }
}
