package com.leontab.chestlog;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.block.DoubleChest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;

public class ChestLogPlugin extends JavaPlugin implements Listener {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int REACH = 6;

    private final Map<UUID, Map<Material, Integer>> before = new HashMap<>();
    private NamespacedKey logKey;
    private int maxEntries;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxEntries = Math.max(1, Math.min(200, getConfig().getInt("entries", 30)));
        logKey = new NamespacedKey(this, "log");
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Both halves of a big chest share the story of the left one. */
    private static Container chestOf(Inventory inventory) {
        InventoryHolder holder = inventory.getHolder();
        if (holder instanceof DoubleChest big) {
            holder = big.getLeftSide();
        }
        return holder instanceof Container chest ? chest : null;
    }

    private static Map<Material, Integer> count(Inventory inventory) {
        Map<Material, Integer> amounts = new TreeMap<>();
        for (ItemStack item : inventory.getContents()) {
            if (item != null && !item.getType().isAir()) {
                amounts.merge(item.getType(), item.getAmount(), Integer::sum);
            }
        }
        return amounts;
    }

    /** Describes the difference, for example "+3 dirt, -1 diamond". */
    static String compare(Map<Material, Integer> before, Map<Material, Integer> after) {
        Set<Material> all = new TreeSet<>(before.keySet());
        all.addAll(after.keySet());
        List<String> changes = new ArrayList<>();
        for (Material type : all) {
            int change = after.getOrDefault(type, 0) - before.getOrDefault(type, 0);
            if (change != 0) {
                changes.add((change > 0 ? "+" : "") + change + " " + type.getKey().getKey());
            }
        }
        return String.join(", ", changes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        if (chestOf(event.getInventory()) != null) {
            before.put(event.getPlayer().getUniqueId(), count(event.getInventory()));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        Map<Material, Integer> old = before.remove(event.getPlayer().getUniqueId());
        Container opened = chestOf(event.getInventory());
        if (old == null || opened == null) {
            return;
        }
        String changes = compare(old, count(event.getInventory()));
        // Someone could have broken the chest. A new state also keeps the items as they are now.
        if (changes.isEmpty() || !(opened.getBlock().getState() instanceof Container chest)) {
            return;
        }
        List<String> lines = read(chest);
        lines.add(LocalDateTime.now().format(TIME) + " " + event.getPlayer().getName() + ": " + changes);
        lines = lines.subList(Math.max(0, lines.size() - maxEntries), lines.size());
        chest.getPersistentDataContainer().set(logKey, PersistentDataType.STRING, String.join("\n", lines));
        chest.update();
    }

    private List<String> read(Container chest) {
        String text = chest.getPersistentDataContainer().get(logKey, PersistentDataType.STRING);
        return text == null ? new ArrayList<>() : new ArrayList<>(List.of(text.split("\n")));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can look at a chest.");
            return true;
        }
        Block block = player.getTargetBlockExact(REACH);
        Container chest = block != null && block.getState() instanceof Container container
                ? chestOf(container.getInventory()) : null;
        if (chest == null) {
            player.sendMessage(ChatColor.RED + "Look at a chest or something similar.");
            return true;
        }
        List<String> lines = read(chest);
        player.sendMessage(lines.isEmpty() ? ChatColor.GRAY + "Nobody changed anything in here."
                : ChatColor.GOLD + "What happened in here:");
        lines.forEach(line -> player.sendMessage(ChatColor.WHITE + line));
        return true;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        before.remove(event.getPlayer().getUniqueId());
    }
}
