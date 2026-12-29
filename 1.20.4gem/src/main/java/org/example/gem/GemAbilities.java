package org.example.gem;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The abilities of all gems, including everything that has to be undone afterwards.
 */
public class GemAbilities implements Listener {
    private static final double RADIUS = 8;
    private static final long MINION_LIFETIME_TICKS = 30 * 20L;

    private final GemPlugin plugin;

    // End times in milliseconds
    private final Map<UUID, Long> lightningArrowsUntil = new HashMap<>();
    private final Map<UUID, Long> swordBlockedUntil = new HashMap<>();

    // Tasks that end an ability. They are cancelled when it ends early, so that an old one never ends a newer use.
    private final Map<UUID, BukkitTask> flightTasks = new HashMap<>();
    private final Map<UUID, BukkitTask> spectatorTasks = new HashMap<>();
    // Written on the player, so that nobody stays in spectator mode after a crash
    private final NamespacedKey modeBeforeSpectatorKey;
    // Summoned mob and the player it belongs to
    private final Map<Mob, UUID> minions = new HashMap<>();

    public GemAbilities(GemPlugin plugin) {
        this.plugin = plugin;
        this.modeBeforeSpectatorKey = new NamespacedKey(plugin, "mode_before_spectator");
    }

    /**
     * @return false if nothing happened, so that no cooldown is started
     */
    public boolean use(Player player, Gem gem) {
        switch (gem.getName()) {
            case "Blade Gem":
                return useBlade(player, gem.getLevel());
            case "Archer Gem":
                return useArcher(player, gem.getLevel());
            case "Wind Gem":
                return useWind(player, gem.getLevel());
            case "Freeze Gem":
                return useFreeze(player, gem.getLevel());
            case "Lava Gem":
                return useLava(player, gem.getLevel());
            default:
                return false;
        }
    }

    private boolean useBlade(Player player, int level) {
        switch (level) {
            case 1:
                List<Player> victims = nearbyPlayers(player);
                if (victims.isEmpty()) {
                    return noTarget(player);
                }
                player.sendMessage("Blade Gem Level 1: Sword summoned to hit players within 8 blocks!");
                for (Player victim : victims) {
                    victim.getWorld().spawnParticle(Particle.SWEEP_ATTACK, victim.getLocation().add(0, 1, 0), 1);
                    victim.damage(6, player);
                }
                return true;
            case 2:
                player.sendMessage("Blade Gem Level 2: You are now immune to damage for 10 seconds!");
                addEffect(player, "resistance", 10, 4);
                return true;
            default:
                player.sendMessage("Blade Gem Level 3: Shockwave activated!");
                player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, player.getLocation().add(0, 1, 0), 30, 3, 0.5, 3);
                for (Player victim : nearbyPlayers(player)) {
                    victim.damage(4, player);
                    Vector push = victim.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0);
                    if (push.lengthSquared() > 0) {
                        push.normalize().multiply(1.5);
                    }
                    victim.setVelocity(push.setY(0.6));
                }
                return true;
        }
    }

    private boolean useArcher(Player player, int level) {
        switch (level) {
            case 1:
                player.sendMessage("Archer Gem Level 1: Your arrows strike with lightning for 15 seconds!");
                lightningArrowsUntil.put(player.getUniqueId(), System.currentTimeMillis() + 15_000);
                return true;
            case 2:
                Block target = player.getTargetBlockExact(40);
                if (target == null) {
                    player.sendMessage("Look at a place within 40 blocks.");
                    return false;
                }
                player.sendMessage("Archer Gem Level 2: Arrows rain from the sky!");
                Location sky = target.getLocation().add(0.5, 12, 0.5);
                for (int i = 0; i < 25; i++) {
                    Location start = sky.clone().add(Math.random() * 8 - 4, Math.random() * 3, Math.random() * 8 - 4);
                    Arrow arrow = start.getWorld().spawnArrow(start, new Vector(0, -1, 0), 1.5f, 2f);
                    arrow.setShooter(player);
                    arrow.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
                }
                return true;
            default:
                player.sendMessage("Archer Gem Level 3: Two demons summoned to aid you!");
                summon(player, EntityType.SKELETON, Material.BOW, 2);
                return true;
        }
    }

    private boolean useWind(Player player, int level) {
        switch (level) {
            case 1:
                if (player.getAllowFlight()) {
                    player.sendMessage("You can already fly.");
                    return false;
                }
                player.sendMessage("Wind Gem Level 1: You can now fly for 15 seconds!");
                player.setAllowFlight(true);
                cancel(flightTasks.put(player.getUniqueId(),
                        Bukkit.getScheduler().runTaskLater(plugin, () -> endFlight(player), 15 * 20L)));
                return true;
            case 2:
                player.sendMessage("Wind Gem Level 2: You are invisible for 20 seconds!");
                addEffect(player, "invisibility", 20, 0);
                return true;
            default:
                if (player.getGameMode() == GameMode.SPECTATOR) {
                    player.sendMessage("You are already in spectator mode.");
                    return false;
                }
                player.sendMessage("Wind Gem Level 3: Entering spectator mode.");
                player.getPersistentDataContainer().set(modeBeforeSpectatorKey, PersistentDataType.STRING,
                        player.getGameMode().name());
                player.setGameMode(GameMode.SPECTATOR);
                cancel(spectatorTasks.put(player.getUniqueId(),
                        Bukkit.getScheduler().runTaskLater(plugin, () -> endSpectator(player), 20 * 20L)));
                return true;
        }
    }

    private boolean useFreeze(Player player, int level) {
        switch (level) {
            case 1:
                List<Player> victims = nearbyPlayers(player);
                if (victims.isEmpty()) {
                    return noTarget(player);
                }
                player.sendMessage("Freeze Gem Level 1: Nearby players slowed.");
                for (Player victim : victims) {
                    addEffect(victim, "slowness", 10, 1);
                }
                return true;
            case 2:
                player.sendMessage("Freeze Gem Level 2: Shooting icy arrows!");
                for (int i = -1; i <= 1; i++) {
                    Vector direction = player.getEyeLocation().getDirection().rotateAroundY(Math.toRadians(8 * i));
                    Arrow arrow = player.launchProjectile(Arrow.class, direction.multiply(2.5));
                    arrow.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
                    arrow.addCustomEffect(effect("slowness", 5, 3), true);
                }
                return true;
            default:
                Entity target = player.getTargetEntity(10);
                if (!(target instanceof Player)) {
                    player.sendMessage("Look at a player within 10 blocks.");
                    return false;
                }
                // The sword stays in the inventory, so it can never get lost
                player.sendMessage("Freeze Gem Level 3: Your opponent's sword is frozen for 10 seconds!");
                target.sendMessage("Your sword is frozen for 10 seconds!");
                swordBlockedUntil.put(target.getUniqueId(), System.currentTimeMillis() + 10_000);
                return true;
        }
    }

    private boolean useLava(Player player, int level) {
        switch (level) {
            case 1:
                player.sendMessage("Lava Gem Level 1: Launching a fireball!");
                player.launchProjectile(Fireball.class);
                return true;
            case 2:
                // Only particles and fire on players, no lava blocks in the world
                player.sendMessage("Lava Gem Level 2: Lava flows around you!");
                player.getWorld().spawnParticle(Particle.LAVA, player.getLocation(), 80, 3, 0.5, 3);
                addEffect(player, "fire_resistance", 10, 0);
                for (Player victim : nearbyPlayers(player)) {
                    victim.damage(4, player);
                    victim.setFireTicks(5 * 20);
                }
                return true;
            default:
                player.sendMessage("Lava Gem Level 3: Summoning wither skeletons!");
                summon(player, EntityType.WITHER_SKELETON, Material.STONE_SWORD, 12);
                return true;
        }
    }

    private void summon(Player owner, EntityType type, Material weapon, int amount) {
        Entity looking = owner.getTargetEntity(10);
        LivingEntity target = looking instanceof LivingEntity ? (LivingEntity) looking : null;

        List<Mob> summoned = new ArrayList<>();
        for (int i = 0; i < amount; i++) {
            Mob mob = (Mob) owner.getWorld().spawnEntity(owner.getLocation(), type);
            mob.setPersistent(false);
            if (mob.getEquipment() != null) {
                mob.getEquipment().setItemInMainHand(new ItemStack(weapon));
                mob.getEquipment().setItemInMainHandDropChance(0);
            }
            addMinion(mob, owner);
            if (target != null) {
                mob.setTarget(target);
            }
            summoned.add(mob);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Mob mob : summoned) {
                minions.remove(mob);
                mob.remove();
            }
        }, MINION_LIFETIME_TICKS);
    }

    void addMinion(Mob mob, Player owner) {
        minions.put(mob, owner.getUniqueId());
    }

    private List<Player> nearbyPlayers(Player player) {
        List<Player> result = new ArrayList<>();
        for (Entity entity : player.getNearbyEntities(RADIUS, RADIUS, RADIUS)) {
            if (!(entity instanceof Player)) {
                continue;
            }
            Player other = (Player) entity;
            boolean canBeHit = other.getGameMode() == GameMode.SURVIVAL || other.getGameMode() == GameMode.ADVENTURE;
            // getNearbyEntities searches a cube, whose corners are farther away than the radius
            boolean inRange = other.getLocation().distanceSquared(player.getLocation()) <= RADIUS * RADIUS;
            if (canBeHit && inRange && !other.isDead()) {
                result.add(other);
            }
        }
        return result;
    }

    private boolean noTarget(Player player) {
        player.sendMessage("There is no player within 8 blocks.");
        return false;
    }

    private void addEffect(LivingEntity entity, String key, int seconds, int amplifier) {
        entity.addPotionEffect(effect(key, seconds, amplifier));
    }

    // Looked up by key, because the constants were renamed in Minecraft 1.20.5
    private PotionEffect effect(String key, int seconds, int amplifier) {
        return new PotionEffect(PotionEffectType.getByKey(NamespacedKey.minecraft(key)), seconds * 20, amplifier);
    }

    private void cancel(BukkitTask task) {
        if (task != null) {
            task.cancel();
        }
    }

    private void endFlight(Player player) {
        BukkitTask task = flightTasks.remove(player.getUniqueId());
        if (task == null) {
            return;
        }
        task.cancel();
        if (player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE) {
            player.setFlying(false);
            player.setAllowFlight(false);
            player.setFallDistance(0);
        }
    }

    private void endSpectator(Player player) {
        cancel(spectatorTasks.remove(player.getUniqueId()));
        String previous = player.getPersistentDataContainer().get(modeBeforeSpectatorKey, PersistentDataType.STRING);
        if (previous == null) {
            return;
        }
        player.getPersistentDataContainer().remove(modeBeforeSpectatorKey);
        if (player.getGameMode() == GameMode.SPECTATOR) {
            player.setGameMode(GameMode.valueOf(previous));
        }
    }

    // Only does something after a crash, because leaving the server ends the spectator mode as well
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        endSpectator(event.getPlayer());
    }

    // Without this, a player who leaves early would keep flying or stay in spectator mode
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        endFlight(event.getPlayer());
        endSpectator(event.getPlayer());
        lightningArrowsUntil.remove(event.getPlayer().getUniqueId());
        // Only expired entries, so that relogging does not unfreeze a sword
        long now = System.currentTimeMillis();
        swordBlockedUntil.values().removeIf(end -> end <= now);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Arrow) || !(event.getEntity().getShooter() instanceof Player)) {
            return;
        }
        Player shooter = (Player) event.getEntity().getShooter();
        if (isActive(lightningArrowsUntil, shooter)) {
            event.getEntity().getWorld().strikeLightning(event.getEntity().getLocation());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSwordHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }
        Player attacker = (Player) event.getDamager();
        boolean sword = attacker.getInventory().getItemInMainHand().getType().name().endsWith("_SWORD");
        if (sword && isActive(swordBlockedUntil, attacker)) {
            event.setCancelled(true);
        }
    }

    // Otherwise the items that a dead player dropped would be gone together with the minion
    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (minions.containsKey(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    // Otherwise the gem would be a farm for bones and wither skeleton skulls
    @EventHandler(ignoreCancelled = true)
    public void onMinionDeath(EntityDeathEvent event) {
        if (minions.containsKey(event.getEntity())) {
            event.getDrops().clear();
            event.setDroppedExp(0);
        }
    }

    // Summoned mobs never attack the player who summoned them
    @EventHandler(ignoreCancelled = true)
    public void onMinionTarget(EntityTargetEvent event) {
        if (!(event.getEntity() instanceof Mob) || event.getTarget() == null) {
            return;
        }
        if (event.getTarget().getUniqueId().equals(minions.get(event.getEntity()))) {
            event.setCancelled(true);
        }
    }

    private boolean isActive(Map<UUID, Long> endTimes, Player player) {
        Long end = endTimes.get(player.getUniqueId());
        if (end == null) {
            return false;
        }
        if (System.currentTimeMillis() >= end) {
            endTimes.remove(player.getUniqueId());
            return false;
        }
        return true;
    }

    public void shutdown() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            endFlight(player);
            endSpectator(player);
        }
        for (Mob mob : minions.keySet()) {
            mob.remove();
        }
        minions.clear();
    }
}
