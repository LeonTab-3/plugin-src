package com.leontab.bloodmoon;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class BloodMoonPlugin extends JavaPlugin implements Listener {

    private static final long NIGHT_START = 13_000;
    private static final long NIGHT_END = 23_000;

    private final Random random = new Random();
    // Worlds where it is night, so that every night rolls the dice only once
    private final Set<UUID> nightWorlds = new HashSet<>();
    private final Set<UUID> bloodMoons = new HashSet<>();
    private NamespacedKey strongMobKey;
    private double chance;
    private double healthMultiplier;
    private double damageMultiplier;
    private int dropMultiplier;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        chance = getConfig().getDouble("chance", 15);
        healthMultiplier = Math.max(1, getConfig().getDouble("health-multiplier", 2));
        damageMultiplier = Math.max(1, getConfig().getDouble("damage-multiplier", 1.5));
        dropMultiplier = Math.max(1, getConfig().getInt("drop-multiplier", 2));
        strongMobKey = new NamespacedKey(this, "strong");

        // A restart in the middle of the night must not roll again
        for (World world : getServer().getWorlds()) {
            if (isNight(world)) {
                nightWorlds.add(world.getUID());
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::checkWorlds, 100, 100);
    }

    private static boolean isNight(World world) {
        return world.getTime() >= NIGHT_START && world.getTime() < NIGHT_END;
    }

    boolean isBloodMoon(World world) {
        return bloodMoons.contains(world.getUID());
    }

    private void checkWorlds() {
        for (World world : getServer().getWorlds()) {
            if (world.getEnvironment() != World.Environment.NORMAL) {
                continue;
            }
            if (!isNight(world)) {
                nightWorlds.remove(world.getUID());
                stop(world);
            } else if (nightWorlds.add(world.getUID()) && random.nextDouble() * 100 < chance) {
                start(world);
            }
        }
    }

    private void start(World world) {
        if (bloodMoons.add(world.getUID())) {
            announce(world, ChatColor.DARK_RED + "" + ChatColor.BOLD + "The blood moon is rising! "
                    + ChatColor.RED + "Monsters are stronger, but drop more.");
        }
    }

    private void stop(World world) {
        if (bloodMoons.remove(world.getUID())) {
            announce(world, ChatColor.GOLD + "The blood moon is over.");
        }
    }

    private void announce(World world, String message) {
        world.getPlayers().forEach(player -> player.sendMessage(message));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        LivingEntity mob = event.getEntity();
        // Only natural spawns, otherwise mob farms with spawners would give double loot
        if (event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.NATURAL
                || !(mob instanceof Monster) || !isBloodMoon(mob.getWorld())) {
            return;
        }
        multiply(mob, Attribute.GENERIC_MAX_HEALTH, healthMultiplier);
        multiply(mob, Attribute.GENERIC_ATTACK_DAMAGE, damageMultiplier);
        mob.setHealth(mob.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        mob.getPersistentDataContainer().set(strongMobKey, PersistentDataType.BYTE, (byte) 1);
    }

    private static void multiply(LivingEntity mob, Attribute attribute, double factor) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(instance.getBaseValue() * factor);
        }
    }

    private boolean isStrong(LivingEntity mob) {
        return mob.getPersistentDataContainer().has(strongMobKey, PersistentDataType.BYTE);
    }

    // Otherwise a mob could pick up a player's items and drop them twice
    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (isStrong(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent event) {
        if (!isStrong(event.getEntity())) {
            return;
        }
        event.setDroppedExp(event.getDroppedExp() * dropMultiplier);
        List<ItemStack> extra = new ArrayList<>();
        for (ItemStack item : event.getDrops()) {
            // Weapons and armor stay single
            if (item != null && item.getMaxStackSize() > 1) {
                for (int i = 1; i < dropMultiplier; i++) {
                    extra.add(item.clone());
                }
            }
        }
        event.getDrops().addAll(extra);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSleep(PlayerBedEnterEvent event) {
        if (isBloodMoon(event.getPlayer().getWorld())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "You cannot sleep during a blood moon.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        World world = sender instanceof Player player ? player.getWorld() : getServer().getWorlds().get(0);
        if (world.getEnvironment() != World.Environment.NORMAL) {
            sender.sendMessage(ChatColor.RED + "There is no moon in this world.");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "start" -> {
                if (!isNight(world)) {
                    world.setTime(NIGHT_START);
                }
                nightWorlds.add(world.getUID());
                start(world);
                sender.sendMessage(ChatColor.GRAY + "Blood moon started.");
            }
            case "stop" -> {
                stop(world);
                sender.sendMessage(ChatColor.GRAY + "Blood moon stopped.");
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
