package com.leontab.traderalert;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class TraderAlertPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static String place(Entity trader) {
        return trader.getLocation().getBlockX() + ", " + trader.getLocation().getBlockY() + ", "
                + trader.getLocation().getBlockZ();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        if (!(event.getEntity() instanceof WanderingTrader trader)) {
            return;
        }
        int glow = Math.max(0, Math.min(600, getConfig().getInt("glow", 30)));
        if (glow > 0) {
            trader.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, glow * 20, 0));
        }
        double radius = getConfig().getDouble("radius", 150);
        for (Player player : trader.getWorld().getPlayers()) {
            if (player.getLocation().distanceSquared(event.getLocation()) <= radius * radius) {
                player.sendMessage(ChatColor.AQUA + "A wandering trader is here: " + place(trader));
                player.playSound(player.getLocation(), Sound.ENTITY_WANDERING_TRADER_AMBIENT, 1, 1);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can look for traders.");
            return true;
        }
        WanderingTrader closest = null;
        for (WanderingTrader trader : player.getWorld().getEntitiesByClass(WanderingTrader.class)) {
            if (closest == null || trader.getLocation().distanceSquared(player.getLocation())
                    < closest.getLocation().distanceSquared(player.getLocation())) {
                closest = trader;
            }
        }
        player.sendMessage(closest == null ? ChatColor.YELLOW + "There is no wandering trader near you."
                : ChatColor.AQUA + "The closest wandering trader is at " + place(closest));
        return true;
    }
}
