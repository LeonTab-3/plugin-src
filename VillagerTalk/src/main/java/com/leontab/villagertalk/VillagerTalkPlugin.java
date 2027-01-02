package com.leontab.villagertalk;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class VillagerTalkPlugin extends JavaPlugin implements Listener {

    private static final double NEAR = 5;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        long ticks = Math.max(1, Math.min(3600, getConfig().getInt("seconds", 15))) * 20L;
        getServer().getScheduler().runTaskTimer(this, () -> getServer().getOnlinePlayers().forEach(this::check), ticks,
                ticks);
    }

    private void check(Player player) {
        if (ThreadLocalRandom.current().nextInt(100) >= getConfig().getInt("percent", 25)) {
            return;
        }
        for (Entity entity : player.getNearbyEntities(NEAR, 3, NEAR)) {
            if (entity instanceof Villager) {
                say(entity, player, topic(player.getWorld()));
                return;
            }
        }
    }

    static String topic(World world) {
        boolean isNight = world.getTime() > 12_500 && world.getTime() < 23_500;
        return isNight ? "night" : world.hasStorm() ? "rain" : "day";
    }

    void say(Entity villager, Player player, String topic) {
        List<String> lines = getConfig().getStringList(topic);
        if (lines.isEmpty()) {
            return;
        }
        String line = lines.get(ThreadLocalRandom.current().nextInt(lines.size())).replace("{name}", player.getName());
        String name = villager.getCustomName() == null ? "Villager" : villager.getCustomName();
        player.sendMessage(ChatColor.GOLD + name + ChatColor.WHITE + ": " + line);
        player.playSound(villager.getLocation(), topic.equals("hit") ? Sound.ENTITY_VILLAGER_NO
                : Sound.ENTITY_VILLAGER_AMBIENT, 1, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Villager && event.getDamager() instanceof Player player) {
            say(event.getEntity(), player, "hit");
        }
    }
}
