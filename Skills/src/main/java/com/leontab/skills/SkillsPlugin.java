package com.leontab.skills;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Ageable;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class SkillsPlugin extends JavaPlugin implements Listener {

    private static final int ORE_POINTS = 5;
    private static final int KILL_POINTS = 10;
    private static final int CROP_POINTS = 2;

    // What every level adds, as a part of 1
    private final Map<Skill, Double> perLevel = new EnumMap<>(Skill.class);
    private int maxLevel;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // More levels would not fit into the stored number
        maxLevel = Math.max(1, Math.min(1000, getConfig().getInt("max-level", 50)));
        for (Skill skill : Skill.values()) {
            perLevel.put(skill, Math.max(0, getConfig().getDouble(skill.setting)) / 100);
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private NamespacedKey keyOf(Skill skill) {
        return new NamespacedKey(this, skill.key());
    }

    int pointsOf(Player player, Skill skill) {
        return player.getPersistentDataContainer().getOrDefault(keyOf(skill), PersistentDataType.INTEGER, 0);
    }

    int levelOf(Player player, Skill skill) {
        return Math.min(maxLevel, Skill.levelFor(pointsOf(player, skill)));
    }

    private double bonusOf(Player player, Skill skill) {
        return levelOf(player, skill) * perLevel.get(skill);
    }

    void addPoints(Player player, Skill skill, int points) {
        int before = levelOf(player, skill);
        int total = Math.min(Skill.pointsFor(maxLevel), pointsOf(player, skill) + points);
        player.getPersistentDataContainer().set(keyOf(skill), PersistentDataType.INTEGER, total);
        int after = levelOf(player, skill);
        if (after > before) {
            player.sendMessage(ChatColor.GREEN + skill.title + " is now level " + after + "! ("
                    + describeBonus(player, skill) + ")");
        }
    }

    private String describeBonus(Player player, Skill skill) {
        return Math.round(bonusOf(player, skill) * 1000) / 10.0 + "% " + skill.perk;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(BlockDropItemEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        BlockState block = event.getBlockState();
        if (block.getType().name().endsWith("_ORE")) {
            // With Silk Touch the ore itself drops. It could be placed and mined again and again.
            if (event.getItems().stream().noneMatch(item -> item.getItemStack().getType() == block.getType())) {
                harvest(player, Skill.MINING, ORE_POINTS, event.getItems());
            }
        } else if (isRipeCrop(block)) {
            harvest(player, Skill.FARMING, CROP_POINTS, event.getItems());
        }
    }

    // Sugar cane and cactus also have an age, but it says nothing about being ripe
    private static boolean isRipeCrop(BlockState block) {
        Material type = block.getType();
        return (type == Material.WHEAT || type == Material.CARROTS || type == Material.POTATOES
                || type == Material.BEETROOTS || type == Material.NETHER_WART || type == Material.COCOA)
                && block.getBlockData() instanceof Ageable crop && crop.getAge() == crop.getMaximumAge();
    }

    private void harvest(Player player, Skill skill, int points, List<Item> drops) {
        if (ThreadLocalRandom.current().nextDouble() < bonusOf(player, skill)) {
            for (Item drop : drops) {
                ItemStack item = drop.getItemStack();
                item.setAmount(Math.min(item.getMaxStackSize(), item.getAmount() * 2));
                drop.setItemStack(item);
            }
        }
        addPoints(player, skill, points);
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Entity attacker = event.getDamager();
        if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            attacker = shooter;
        }
        // Fights between players stay fair
        if (attacker instanceof Player player && !(event.getEntity() instanceof Player)) {
            event.setDamage(event.getDamage() * (1 + bonusOf(player, Skill.FIGHTING)));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        if (event.getEntity() instanceof Monster && event.getEntity().getKiller() != null) {
            addPoints(event.getEntity().getKiller(), Skill.FIGHTING, KILL_POINTS);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have skills.");
            return true;
        }
        player.sendMessage(ChatColor.GOLD + "Your skills:");
        for (Skill skill : Skill.values()) {
            int level = levelOf(player, skill);
            String progress = level == maxLevel ? "highest level"
                    : pointsOf(player, skill) + " of " + Skill.pointsFor(level + 1) + " points";
            player.sendMessage(ChatColor.YELLOW + skill.title + " " + level + ChatColor.GRAY + " (" + progress + ") "
                    + describeBonus(player, skill));
        }
        return true;
    }
}
