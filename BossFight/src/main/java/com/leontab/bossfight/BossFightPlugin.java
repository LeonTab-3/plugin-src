package com.leontab.bossfight;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class BossFightPlugin extends JavaPlugin implements Listener {

    private static final int BOSS_EXP = 500;

    private final List<ItemStack> rewardsForEveryone = new ArrayList<>();
    private final List<ItemStack> rewardsForBest = new ArrayList<>();
    private NamespacedKey minionKey;
    private String name;
    private double maxHealth;
    private double hitDamage;
    private int minionCount;
    private int maxSeconds;
    private double minDamagePercent;

    // Only during a fight
    private WitherSkeleton boss;
    private BossBar bar;
    private int secondsLeft;
    private int phase;
    private final Map<UUID, Double> damageDealt = new HashMap<>();
    private final List<Zombie> minions = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        minionKey = new NamespacedKey(this, "minion");
        name = ChatColor.translateAlternateColorCodes('&', getConfig().getString("name", "Boss"));
        maxHealth = Math.min(1024, Math.max(1, getConfig().getDouble("health", 300)));
        hitDamage = Math.max(0, getConfig().getDouble("damage", 9));
        minionCount = Math.max(0, getConfig().getInt("minions", 4));
        maxSeconds = Math.max(1, getConfig().getInt("max-minutes", 15)) * 60;
        minDamagePercent = getConfig().getDouble("rewards.min-damage-percent", 5);
        loadRewards("rewards.everyone", rewardsForEveryone);
        loadRewards("rewards.best", rewardsForBest);

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::tick, 20, 20);
    }

    @Override
    public void onDisable() {
        if (boss != null) {
            boss.remove();
            cleanUp();
        }
    }

    private void loadRewards(String path, List<ItemStack> target) {
        for (String line : getConfig().getStringList(path)) {
            try {
                target.add(parseItem(line));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Reward \"" + line + "\" in the config.yml is wrong: " + e.getMessage());
            }
        }
    }

    /** Reads an item such as "DIAMOND 4". */
    private static ItemStack parseItem(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (material == null || material.isAir() || !material.isItem()) {
            throw new IllegalArgumentException("unknown item " + parts[0]);
        }
        int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
        if (amount < 1 || amount > material.getMaxStackSize()) {
            throw new IllegalArgumentException("the amount must be between 1 and " + material.getMaxStackSize());
        }
        return new ItemStack(material, amount);
    }

    LivingEntity getBoss() {
        return boss;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "spawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Only players can spawn the boss, it appears where they stand.");
                } else if (boss != null) {
                    sender.sendMessage(ChatColor.RED + "There already is a boss.");
                } else {
                    startFight(player.getLocation());
                }
            }
            case "stop" -> {
                if (boss == null) {
                    sender.sendMessage(ChatColor.RED + "There is no boss.");
                } else {
                    boss.remove();
                    cleanUp();
                    sender.sendMessage(ChatColor.GRAY + "The boss is gone.");
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void startFight(Location location) {
        boss = location.getWorld().spawn(location, WitherSkeleton.class);
        boss.setPersistent(false); // Never left behind in the world after a crash
        boss.setCustomName(name);
        boss.setCustomNameVisible(true);
        boss.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(maxHealth);
        boss.setHealth(maxHealth);

        damageDealt.clear();
        phase = 1;
        secondsLeft = maxSeconds;
        bar = Bukkit.createBossBar(name, BarColor.RED, BarStyle.SEGMENTED_12);
        Bukkit.getOnlinePlayers().forEach(bar::addPlayer);
        Bukkit.broadcastMessage(name + ChatColor.RED + " has appeared at X " + location.getBlockX() + ", Y "
                + location.getBlockY() + ", Z " + location.getBlockZ() + "!");
    }

    // Leaves the boss itself alone, because a dying boss should be seen falling over
    private void cleanUp() {
        boss = null;
        bar.removeAll();
        bar = null;
        minions.forEach(Entity::remove);
        minions.clear();
    }

    private void tick() {
        if (boss == null) {
            return;
        }
        // Not valid: everyone went away and the server removed the boss
        if (--secondsLeft <= 0 || !boss.isValid()) {
            boss.remove();
            cleanUp();
            Bukkit.broadcastMessage(name + ChatColor.GRAY + " got bored and left.");
            return;
        }
        bar.setProgress(Math.max(0, Math.min(1, boss.getHealth() / maxHealth)));
        nextPhase();
    }

    private void nextPhase() {
        double left = boss.getHealth() / maxHealth;
        if (phase == 1 && left <= 2 / 3.0) {
            phase = 2;
            spawnMinions();
        }
        if (phase == 2 && left <= 1 / 3.0) {
            phase = 3;
            spawnMinions();
            boss.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
            Bukkit.broadcastMessage(name + ChatColor.RED + " is getting angry!");
        }
    }

    private void spawnMinions() {
        for (int i = 0; i < minionCount; i++) {
            Zombie minion = boss.getWorld().spawn(boss.getLocation(), Zombie.class);
            minion.setPersistent(false);
            minion.setCustomName(ChatColor.RED + "Servant");
            minion.getPersistentDataContainer().set(minionKey, PersistentDataType.BYTE, (byte) 1);
            minions.add(minion);
        }
    }

    // Set here instead of as an attribute, so that the weapon of the boss does not add to it
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBossHits(EntityDamageByEntityEvent event) {
        if (event.getDamager().equals(boss)) {
            event.setDamage(hitDamage);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBossIsHit(EntityDamageByEntityEvent event) {
        if (!event.getEntity().equals(boss)) {
            return;
        }
        Player attacker = null;
        if (event.getDamager() instanceof Player player) {
            attacker = player;
        } else if (event.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            attacker = shooter;
        }
        if (attacker != null) {
            // The last hit counts only for the health that was left
            damageDealt.merge(attacker.getUniqueId(), Math.min(event.getFinalDamage(), boss.getHealth()), Double::sum);
        }
    }

    // Otherwise the items that a dead player dropped would be gone together with the boss
    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity().equals(boss) || minions.contains(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        if (event.getEntity().getPersistentDataContainer().has(minionKey, PersistentDataType.BYTE)) {
            event.getDrops().clear();
            return;
        }
        if (event.getEntity().equals(boss)) {
            event.getDrops().clear();
            event.setDroppedExp(BOSS_EXP);
            cleanUp();
            giveRewards();
        }
    }

    private void giveRewards() {
        double total = 0;
        UUID best = null;
        for (Map.Entry<UUID, Double> entry : damageDealt.entrySet()) {
            total += entry.getValue();
            if (best == null || entry.getValue() > damageDealt.get(best)) {
                best = entry.getKey();
            }
        }
        if (best == null) {
            Bukkit.broadcastMessage(name + ChatColor.GRAY + " died without a fight.");
            return;
        }
        Bukkit.broadcastMessage(name + ChatColor.GREEN + " has been defeated! Most damage: "
                + Bukkit.getOfflinePlayer(best).getName());

        for (Map.Entry<UUID, Double> entry : damageDealt.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            double percent = entry.getValue() / total * 100;
            if (player == null || percent < minDamagePercent) {
                continue;
            }
            player.sendMessage(ChatColor.GREEN + "You dealt " + Math.round(percent) + "% of the damage.");
            give(player, rewardsForEveryone);
            if (entry.getKey().equals(best)) {
                give(player, rewardsForBest);
            }
        }
    }

    private void give(Player player, List<ItemStack> items) {
        for (ItemStack item : items) {
            // Whatever does not fit into the inventory falls on the ground. Dead players lose what is in it.
            for (ItemStack rest : player.isDead() ? List.of(item.clone())
                    : player.getInventory().addItem(item.clone()).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (bar != null) {
            bar.addPlayer(event.getPlayer());
        }
    }
}
