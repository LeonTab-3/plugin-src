package com.leontab.pinata;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The pinata is a sheep that changes its color with every hit. */
public class PinataPlugin extends JavaPlugin implements Listener {

    private final Random random = new Random();
    private List<ItemStack> sweets;
    private List<ItemStack> presents;
    private double sweetsChance;
    private Sheep pinata; // null = no pinata
    private int hitsLeft;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        sweets = parse("sweets");
        presents = parse("presents");
        sweetsChance = Math.max(0, Math.min(100, getConfig().getDouble("sweets-chance", 30))) / 100;
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        removePinata();
    }

    private List<ItemStack> parse(String setting) {
        List<ItemStack> items = new ArrayList<>();
        for (String line : getConfig().getStringList(setting)) {
            String[] parts = line.trim().split("\\s+");
            Material material = Material.matchMaterial(parts[0]);
            try {
                int amount = parts.length == 1 ? 1 : Integer.parseInt(parts[1]);
                if (material != null && material.isItem() && !material.isAir() && amount >= 1
                        && amount <= material.getMaxStackSize()) {
                    items.add(new ItemStack(material, amount));
                    continue;
                }
            } catch (NumberFormatException e) {
                // Handled below
            }
            getLogger().warning("The item \"" + line + "\" in the config.yml is wrong.");
        }
        return items;
    }

    Sheep getPinata() {
        return pinata;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command, because a pinata needs a place.");
            return true;
        }
        boolean start = args.length == 1 && args[0].equalsIgnoreCase("start");
        if (!start && (args.length != 1 || !args[0].equalsIgnoreCase("stop"))) {
            return false;
        }
        // It could have disappeared, for example with /kill
        if (pinata != null && !pinata.isValid()) {
            pinata = null;
        }
        if (start == (pinata != null)) {
            player.sendMessage(ChatColor.RED + (start ? "There already is a pinata." : "There is no pinata."));
        } else if (start) {
            start(player.getLocation());
        } else {
            removePinata();
            Bukkit.broadcastMessage(ChatColor.YELLOW + "The pinata is gone.");
        }
        return true;
    }

    private void start(Location place) {
        pinata = (Sheep) place.getWorld().spawnEntity(place, EntityType.SHEEP);
        pinata.setPersistent(false); // Does not stay in the world after a crash
        hitsLeft = Math.max(Math.max(1, getConfig().getInt("min-hits", 20)),
                getConfig().getInt("hits-per-player", 15) * Bukkit.getOnlinePlayers().size());
        pinata.setCustomNameVisible(true);
        changeLook();
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "A pinata is at x " + place.getBlockX() + ", y "
                + place.getBlockY() + ", z " + place.getBlockZ() + "! Hit it until the presents fall out.");
    }

    private void changeLook() {
        DyeColor[] colors = DyeColor.values();
        pinata.setColor(colors[random.nextInt(colors.length)]);
        pinata.setCustomName(ChatColor.LIGHT_PURPLE + "Pinata " + ChatColor.WHITE + hitsLeft);
    }

    private void removePinata() {
        if (pinata != null) {
            pinata.remove();
            pinata = null;
        }
    }

    // Only the hits count. Nothing else can hurt it, so it does not drown or fall to death.
    @EventHandler(priority = EventPriority.HIGH)
    public void onDamage(EntityDamageEvent event) {
        if (!event.getEntity().equals(pinata)) {
            return;
        }
        event.setCancelled(true);
        if (event instanceof EntityDamageByEntityEvent hit && hit.getDamager() instanceof Player player
                && event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            hit(player);
        }
    }

    private void hit(Player player) {
        hitsLeft--;
        Location place = pinata.getLocation();
        if (hitsLeft > 0) {
            if (!sweets.isEmpty() && random.nextDouble() < sweetsChance) {
                drop(place, sweets.get(random.nextInt(sweets.size())));
            }
            changeLook();
            place.getWorld().playSound(place, Sound.BLOCK_NOTE_BLOCK_BELL, 1, 0.5f + random.nextFloat());
            return;
        }
        removePinata();
        presents.forEach(item -> drop(place, item));
        place.getWorld().playSound(place, Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + player.getName() + " broke the pinata!");
    }

    private static void drop(Location place, ItemStack item) {
        place.getWorld().dropItemNaturally(place, item.clone());
    }

    // No wool and no lambs
    @EventHandler(priority = EventPriority.LOW)
    public void onUse(PlayerInteractEntityEvent event) {
        if (event.getRightClicked().equals(pinata)) {
            event.setCancelled(true);
        }
    }
}
