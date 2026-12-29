package com.leontab.dailyreward;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailyRewardPlugin extends JavaPlugin implements Listener {

    static final int DAYS = 7;
    static final int FIRST_SLOT = 10; // The seven days fill the middle row

    private final List<ItemStack> rewards = new ArrayList<>();
    private NamespacedKey lastClaimKey;
    private NamespacedKey streakKey;
    // The tests set this to other days
    Clock clock = Clock.systemDefaultZone();

    // Marks our own GUI, so that a renamed chest is never mistaken for it
    private static class DailyHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        lastClaimKey = new NamespacedKey(this, "last-claim");
        streakKey = new NamespacedKey(this, "streak");

        List<String> lines = getConfig().getStringList("rewards");
        for (int i = 0; i < DAYS; i++) {
            rewards.add(parseReward(i < lines.size() ? lines.get(i) : ""));
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        // Without the plugin nothing would stop players from taking the items out of the menu
        for (Player player : Bukkit.getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (top != null && top.getHolder() instanceof DailyHolder) {
                player.closeInventory();
            }
        }
    }

    /** Reads an item such as "DIAMOND 4". A mistake must not cost the players their reward, so it becomes bread. */
    private ItemStack parseReward(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            if (material != null && material.isItem() && !material.isAir()
                    && amount >= 1 && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException e) {
            // Reported below
        }
        getLogger().warning("Reward \"" + line + "\" in the config.yml is wrong or missing, using bread.");
        return new ItemStack(Material.BREAD);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private long lastClaim(Player player) {
        return player.getPersistentDataContainer().getOrDefault(lastClaimKey, PersistentDataType.LONG, Long.MIN_VALUE);
    }

    boolean canClaim(Player player) {
        return lastClaim(player) < today().toEpochDay();
    }

    /** The day from 0 to 6 that the player claims next, or claimed today. */
    int currentDay(Player player) {
        int streak = player.getPersistentDataContainer().getOrDefault(streakKey, PersistentDataType.INTEGER, 0);
        if (!canClaim(player)) {
            return (streak - 1) % DAYS;
        }
        boolean claimedYesterday = lastClaim(player) == today().toEpochDay() - 1;
        return claimedYesterday ? streak % DAYS : 0;
    }

    boolean claim(Player player) {
        if (!canClaim(player)) {
            return false;
        }
        int day = currentDay(player);
        PersistentDataContainer data = player.getPersistentDataContainer();
        data.set(streakKey, PersistentDataType.INTEGER, day + 1);
        data.set(lastClaimKey, PersistentDataType.LONG, today().toEpochDay());

        // Whatever does not fit into the inventory falls on the ground
        for (ItemStack rest : player.getInventory().addItem(rewards.get(day).clone()).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
        player.sendMessage(ChatColor.GREEN + "You claimed your reward for day " + (day + 1)
                + ". Come back tomorrow for the next one!");
        return true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players get daily rewards.");
            return true;
        }
        DailyHolder holder = new DailyHolder();
        holder.inventory = Bukkit.createInventory(holder, 27, "Daily Rewards");
        fill(holder.inventory, player);
        player.openInventory(holder.inventory);
        return true;
    }

    private void fill(Inventory gui, Player player) {
        ItemStack pane = named(new ItemStack(Material.BLACK_STAINED_GLASS_PANE), " ", null);
        for (int i = 0; i < gui.getSize(); i++) {
            gui.setItem(i, pane);
        }

        int current = currentDay(player);
        boolean canClaim = canClaim(player);
        for (int day = 0; day < DAYS; day++) {
            String title = "Day " + (day + 1);
            ItemStack icon;
            if (day < current || (day == current && !canClaim)) {
                icon = named(new ItemStack(Material.GRAY_DYE), ChatColor.GRAY + title, ChatColor.GRAY + "Claimed");
            } else if (day == current) {
                icon = named(rewards.get(day).clone(), ChatColor.GREEN + title, ChatColor.YELLOW + "Click to claim");
            } else {
                icon = named(rewards.get(day).clone(), ChatColor.RED + title, ChatColor.GRAY + "Not yet");
            }
            gui.setItem(FIRST_SLOT + day, icon);
        }
    }

    private static ItemStack named(ItemStack item, String name, String lore) {
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        if (lore != null) {
            meta.setLore(List.of(lore));
        }
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory gui = event.getView().getTopInventory();
        if (!(gui.getHolder() instanceof DailyHolder)) {
            return;
        }
        event.setCancelled(true);
        Player player = (Player) event.getWhoClicked();
        if (event.getRawSlot() == FIRST_SLOT + currentDay(player) && claim(player)) {
            fill(gui, player);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DailyHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (canClaim(event.getPlayer())) {
            event.getPlayer().sendMessage(ChatColor.GREEN + "Your daily reward is waiting. Type /daily to get it.");
        }
    }
}
