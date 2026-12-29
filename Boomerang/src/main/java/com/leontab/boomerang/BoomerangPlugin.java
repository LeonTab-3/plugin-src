package com.leontab.boomerang;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BoomerangPlugin extends JavaPlugin implements Listener {

    private static final double SPEED = 0.9; // Blocks per tick
    private static final int MAX_TICKS = 100; // Then it is stuck somewhere

    // The boomerang itself stays in the inventory, so it can never get lost. Only a copy flies.
    private final Map<UUID, Flight> flights = new HashMap<>();
    private NamespacedKey key;
    private double damage;
    private int outTicks;

    /** The item in the air and everybody it has already hit. */
    private static class Flight {
        final Item item;
        final Vector direction;
        final Set<Entity> hit = new HashSet<>();
        int ticks;
        boolean back;

        Flight(Item item, Vector direction) {
            this.item = item;
            this.direction = direction;
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "boomerang");
        damage = Math.max(0, getConfig().getDouble("damage", 5));
        outTicks = (int) (Math.max(3, Math.min(40, getConfig().getInt("distance", 14))) / SPEED);
        ShapedRecipe recipe = new ShapedRecipe(key, createItem());
        recipe.shape("SS", "SI");
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('I', Material.IRON_INGOT);
        getServer().addRecipe(recipe);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::moveAll, 1, 1);
    }

    // Otherwise a /reload would try to add the recipe a second time
    @Override
    public void onDisable() {
        getServer().removeRecipe(key);
        flights.values().forEach(flight -> flight.item.remove());
        flights.clear();
    }

    ItemStack createItem() {
        // An item that nothing is made of
        ItemStack item = new ItemStack(Material.WARPED_FUNGUS_ON_A_STICK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Boomerang");
        meta.setLore(List.of(ChatColor.GRAY + "Right-click to throw it"));
        meta.setUnbreakable(true);
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    private boolean isBoomerang(ItemStack item) {
        return item != null && item.getType() == Material.WARPED_FUNGUS_ON_A_STICK && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    boolean isFlying(Player player) {
        return flights.containsKey(player.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Boomerang: " + ChatColor.YELLOW
                + "craft it from three sticks and an iron ingot in a square, with the iron at the bottom right.");
        return true;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (!isBoomerang(event.getItem()) || event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        // Doors and chests still open with a boomerang in the hand
        if (event.getClickedBlock() != null && event.getClickedBlock().getType().isInteractable()
                && !event.getPlayer().isSneaking()) {
            return;
        }
        Player player = event.getPlayer();
        if (isFlying(player)) {
            return;
        }
        Location eyes = player.getEyeLocation();
        Item item = player.getWorld().dropItem(eyes, createItem());
        item.setPickupDelay(Short.MAX_VALUE);
        item.setGravity(false);
        item.setPersistent(false); // Never saved with the world, not even after a crash
        Flight flight = new Flight(item, eyes.getDirection().multiply(SPEED));
        item.setVelocity(flight.direction);
        flights.put(player.getUniqueId(), flight);
        player.getWorld().playSound(eyes, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, 1.5f);
    }

    private void moveAll() {
        // A hit can kill a player, and that may change the map
        for (UUID id : List.copyOf(flights.keySet())) {
            Player player = Bukkit.getPlayer(id);
            Flight flight = flights.get(id);
            if (flight != null && (player == null || !move(player, flight))) {
                stop(id);
            }
        }
    }

    /** Returns false when the flight is over. */
    private boolean move(Player player, Flight flight) {
        Item item = flight.item;
        flight.ticks++;
        if (player.isDead() || !item.isValid() || !item.getWorld().equals(player.getWorld())
                || flight.ticks > MAX_TICKS) {
            return false;
        }
        for (Entity entity : item.getWorld().getNearbyEntities(item.getLocation(), 0.8, 0.8, 0.8)) {
            if (entity instanceof LivingEntity victim && !(entity instanceof ArmorStand) && !entity.equals(player)
                    && flight.hit.add(entity)) {
                victim.damage(damage, player);
            }
        }
        Vector way = player.getEyeLocation().toVector().subtract(item.getLocation().toVector());
        if (!flight.back) {
            // A wall slows it down
            flight.back = flight.ticks >= outTicks
                    || flight.ticks > 2 && item.getVelocity().lengthSquared() < SPEED * SPEED / 4;
            item.setVelocity(flight.direction);
            if (flight.back) {
                flight.hit.clear(); // It can hit everybody again on the way back
            }
        }
        if (flight.back) {
            if (way.lengthSquared() < 2) {
                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 1);
                return false;
            }
            item.setVelocity(way.normalize().multiply(SPEED));
        }
        return true;
    }

    private void stop(UUID id) {
        Flight flight = flights.remove(id);
        if (flight != null) {
            flight.item.remove();
        }
    }

    private boolean isInTheAir(Item item) {
        return flights.values().stream().anyMatch(flight -> flight.item.equals(item));
    }

    // Nobody can get the copy

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (isInTheAir(event.getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHopper(InventoryPickupItemEvent event) {
        if (isInTheAir(event.getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stop(event.getPlayer().getUniqueId());
    }
}
