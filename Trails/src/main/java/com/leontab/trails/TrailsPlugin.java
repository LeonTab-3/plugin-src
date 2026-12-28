package com.leontab.trails;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

public class TrailsPlugin extends JavaPlugin implements Listener {

    private static final int SIZE = 18;
    private static final int OFF_SLOT = 17;

    private static class TrailMenu implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private NamespacedKey trailKey;

    @Override
    public void onEnable() {
        trailKey = new NamespacedKey(this, "trail");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        // Without the plugin nothing would stop players from taking the items out of the menu
        for (Player player : Bukkit.getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (top != null && top.getHolder() instanceof TrailMenu) {
                player.closeInventory();
            }
        }
    }

    Trail trailOf(Player player) {
        return Trail.find(player.getPersistentDataContainer().get(trailKey, PersistentDataType.STRING));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            openMenu(player);
        } else {
            sender.sendMessage("Only players have trails.");
        }
        return true;
    }

    private void openMenu(Player player) {
        TrailMenu menu = new TrailMenu();
        menu.inventory = Bukkit.createInventory(menu, SIZE, "Trails");
        Trail current = trailOf(player);
        for (Trail trail : Trail.values()) {
            menu.inventory.setItem(trail.ordinal(), icon(trail.icon, trail == current
                    ? ChatColor.GREEN + trail.title + " (on)" : ChatColor.YELLOW + trail.title));
        }
        menu.inventory.setItem(OFF_SLOT, icon(Material.BARRIER, ChatColor.RED + "No trail"));
        player.openInventory(menu.inventory);
    }

    private static ItemStack icon(Material material, String name) {
        ItemStack icon = new ItemStack(material);
        ItemMeta meta = icon.getItemMeta();
        meta.setDisplayName(name);
        icon.setItemMeta(meta);
        return icon;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof TrailMenu)) {
            return;
        }
        event.setCancelled(true);
        // Slots of the player's own inventory have higher numbers than those of the menu
        int slot = event.getRawSlot();
        if (!(event.getWhoClicked() instanceof Player player)
                || slot != OFF_SLOT && (slot < 0 || slot >= Trail.values().length)) {
            return;
        }
        if (slot == OFF_SLOT) {
            player.getPersistentDataContainer().remove(trailKey);
            player.sendMessage(ChatColor.YELLOW + "Your trail is off.");
        } else {
            Trail trail = Trail.values()[slot];
            player.getPersistentDataContainer().set(trailKey, PersistentDataType.STRING, trail.name());
            player.sendMessage(ChatColor.GREEN + "Your trail: " + trail.title);
        }
        // Closing it inside the event can confuse the server
        getServer().getScheduler().runTask(this, () -> player.closeInventory());
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof TrailMenu) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location from = event.getFrom();
        if (event.getTo() == null || from.toVector().equals(event.getTo().toVector())) {
            return; // Only looked around
        }
        // A trail would give away players who hide
        if (player.isSneaking() || player.getGameMode() == GameMode.SPECTATOR
                || player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            return;
        }
        Trail trail = trailOf(player);
        if (trail != null) {
            player.getWorld().spawnParticle(trail.particle, from.getX(), from.getY() + 0.2, from.getZ(), 1,
                    0.2, 0.1, 0.2, 0);
        }
    }
}
