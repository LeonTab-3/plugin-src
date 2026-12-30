package com.leontab.staffmode;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** In the staff mode players fly, cannot be hurt and cannot change the world. Afterwards everything is as before. */
public class StaffModePlugin extends JavaPlugin implements Listener {

    private DataFile data; // "<uuid>.items", ".place", ".mode", ".health", ".food", ".level", ".exp"

    @Override
    public void onEnable() {
        data = new DataFile(this, "waiting.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        if (data != null) {
            // Without the plugin nobody could leave the staff mode
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (isHelping(player)) {
                    leave(player);
                }
            }
        }
    }

    boolean isHelping(Player player) {
        return data.yaml.contains(player.getUniqueId().toString());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use the staff mode.");
        } else if (isHelping(player)) {
            leave(player);
            player.sendMessage(ChatColor.YELLOW + "You play again.");
        } else if (player.isDead()) {
            player.sendMessage(ChatColor.RED + "You are dead.");
        } else {
            enter(player);
            player.sendMessage(ChatColor.GREEN + "You are in the staff mode. Your items are safe.");
        }
        return true;
    }

    private void enter(Player player) {
        player.closeInventory();
        String id = player.getUniqueId().toString();
        data.yaml.set(id + ".items", Stream.of(player.getInventory().getContents())
                .map(item -> item == null ? null : item.clone()).collect(Collectors.toCollection(ArrayList::new)));
        data.yaml.set(id + ".place", player.getLocation());
        data.yaml.set(id + ".mode", player.getGameMode().name());
        data.yaml.set(id + ".health", player.getHealth());
        data.yaml.set(id + ".food", player.getFoodLevel());
        data.yaml.set(id + ".level", player.getLevel());
        data.yaml.set(id + ".exp", player.getExp());
        data.save();
        player.getInventory().clear();
        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(true);
        player.setFlying(true);
    }

    private void leave(Player player) {
        player.closeInventory();
        String id = player.getUniqueId().toString();
        ConfigurationSection saved = data.yaml.getConfigurationSection(id);
        player.leaveVehicle();
        Location place = saved.getLocation("place");
        if (place != null && place.isWorldLoaded()) {
            player.teleport(place);
        }
        player.setGameMode(GameMode.valueOf(saved.getString("mode", "SURVIVAL")));
        boolean canFly = player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR;
        if (!canFly) {
            player.setFlying(false);
            player.setAllowFlight(false);
        }
        List<?> items = saved.getList("items", List.of());
        ItemStack[] contents = new ItemStack[player.getInventory().getSize()];
        for (int slot = 0; slot < Math.min(contents.length, items.size()); slot++) {
            contents[slot] = (ItemStack) items.get(slot);
        }
        player.getInventory().setContents(contents);
        player.setHealth(Math.max(1, Math.min(saved.getDouble("health", 20),
                player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue())));
        player.setFoodLevel(saved.getInt("food", 20));
        player.setLevel(saved.getInt("level"));
        player.setExp((float) saved.getDouble("exp"));
        player.setFallDistance(0);
        data.yaml.set(id, null);
        data.save();
    }

    private void forbid(Entity entity, Cancellable event) {
        if (entity instanceof Player player && isHelping(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDamage(EntityDamageEvent event) {
        forbid(event.getEntity(), event);
        if (event instanceof EntityDamageByEntityEvent hit) {
            forbid(hit.getDamager(), event);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onBreak(BlockBreakEvent event) {
        forbid(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPlace(BlockPlaceEvent event) {
        forbid(event.getPlayer(), event);
    }

    // Items that are picked up now would be lost afterwards, and dropped ones could be given away
    @EventHandler(priority = EventPriority.LOW)
    public void onPickup(EntityPickupItemEvent event) {
        forbid(event.getEntity(), event);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDrop(PlayerDropItemEvent event) {
        forbid(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onClick(InventoryClickEvent event) {
        forbid(event.getWhoClicked(), event);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onTarget(EntityTargetEvent event) {
        forbid(event.getTarget(), event);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onHunger(FoodLevelChangeEvent event) {
        forbid(event.getEntity(), event);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (isHelping(event.getPlayer())) {
            leave(event.getPlayer());
        }
    }

    /** After a crash of the server. */
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (isHelping(event.getPlayer())) {
            leave(event.getPlayer());
        }
    }
}
