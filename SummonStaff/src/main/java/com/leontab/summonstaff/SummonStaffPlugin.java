package com.leontab.summonstaff;

import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SummonStaffPlugin extends JavaPlugin implements Listener {

    private SpecialItem staff;
    final Set<Wolf> ghosts = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        staff = new SpecialItem(this, "summonstaff", Material.BONE, "Summoner's staff", "Calls ghost wolves")
                .craftedFrom(1, "BLB", " S ", " S ", Map.of('B', Material.BONE, 'L', Material.SOUL_LANTERN, 'S',
                        Material.STICK));
        new RightClick(this, staff, getConfig().getDouble("cooldown", 60), this::summon);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        ghosts.forEach(Entity::remove);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return staff.give(sender, args);
    }

    private void summon(Player player) {
        int amount = Math.max(1, Math.min(10, getConfig().getInt("wolves", 3)));
        int seconds = Math.max(1, Math.min(600, getConfig().getInt("seconds", 30)));
        List<Wolf> pack = new ArrayList<>();
        for (int i = 0; i < amount; i++) {
            Wolf wolf = player.getWorld().spawn(player.getLocation(), Wolf.class);
            wolf.setOwner(player);
            wolf.setTamed(true);
            wolf.setPersistent(false);
            wolf.setCustomName(ChatColor.AQUA + "Ghost wolf");
            wolf.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, seconds * 20, 1));
            wolf.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, seconds * 20, 0));
            pack.add(wolf);
        }
        ghosts.addAll(pack);
        player.playSound(player.getLocation(), Sound.ENTITY_WOLF_AMBIENT, 1, 0.7f);
        getServer().getScheduler().runTaskLater(this, () -> pack.forEach(wolf -> {
            wolf.getWorld().playEffect(wolf.getLocation(), Effect.SMOKE, BlockFace.UP);
            wolf.remove();
            ghosts.remove(wolf);
        }), seconds * 20L);
    }

    /** Ghosts have no puppies, no loot and no experience. */
    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Wolf wolf && ghosts.remove(wolf)) {
            event.getDrops().clear();
            event.setDroppedExp(0);
            event.getEntity().remove();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreed(EntityBreedEvent event) {
        if (ghosts.contains(event.getMother()) || ghosts.contains(event.getFather())) {
            event.setCancelled(true);
        }
    }
}
