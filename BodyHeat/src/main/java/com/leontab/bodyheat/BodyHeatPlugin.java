package com.leontab.bodyheat;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BodyHeatPlugin extends JavaPlugin implements Listener {

    private static final int STEP = 4;
    private static final int LIMIT = 100;
    private static final int WARNING = 60;

    private final Map<UUID, Integer> heat = new HashMap<>(); // From -100 to 100

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> getServer().getOnlinePlayers().forEach(this::check), 40,
                40);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            int now = heat.getOrDefault(player.getUniqueId(), 0);
            player.sendMessage(ChatColor.AQUA + "Your heat: " + now + " (" + describe(now) + ")");
        } else {
            sender.sendMessage("Only players can feel something.");
        }
        return true;
    }

    static String describe(int heat) {
        return heat <= -LIMIT ? "freezing" : heat <= -WARNING ? "very cold" : heat < -20 ? "cold"
                : heat <= 20 ? "fine" : heat < WARNING ? "warm" : heat < LIMIT ? "very hot" : "burning";
    }

    /**
     * How warm a player gets at such a place after a while.
     *
     * @param biome   the temperature of the biome: 0 in snow, 0.8 in plains and 2 in deserts
     * @param leather the worn pieces of leather armor
     * @param metal   the worn pieces of all other armor
     */
    static int goal(double biome, boolean isNight, boolean isOutside, boolean isWet, int light, int leather,
            int metal) {
        double goal = biome < 0.2 ? -110 + biome * 100 : biome > 1.5 && isOutside && !isNight ? 90 : 0;
        if (goal <= 0) {
            goal += (isNight && isOutside ? -25 : 0) + (isWet && biome < 0.5 ? -60 : 0) + (isOutside ? 0 : 30)
                    + leather * 25 + (light > 11 ? 90 : 0);
            return (int) Math.max(-130, Math.min(0, goal));
        }
        goal += metal * 10 + leather * 5;
        return isWet ? 0 : (int) Math.min(130, goal);
    }

    private void check(Player player) {
        if (player.isDead() || player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR
                || !getConfig().getStringList("worlds").contains(player.getWorld().getName())) {
            heat.remove(player.getUniqueId());
            return;
        }
        Block block = player.getLocation().getBlock();
        int leather = 0;
        int metal = 0;
        for (ItemStack armor : player.getInventory().getArmorContents()) {
            if (armor != null && !armor.getType().isAir()) {
                boolean isLeather = armor.getType().name().startsWith("LEATHER_");
                leather += isLeather ? 1 : 0;
                metal += isLeather ? 0 : 1;
            }
        }
        long time = player.getWorld().getTime();
        change(player, goal(block.getTemperature(), time > 13_000 && time < 23_000, block.getLightFromSky() > 12,
                player.isInWaterOrRain(), block.getLightFromBlocks(), leather, metal));
    }

    void change(Player player, int goal) {
        int before = heat.getOrDefault(player.getUniqueId(), 0);
        int now = before < goal ? Math.min(goal, before + STEP) : Math.max(goal, before - STEP);
        heat.put(player.getUniqueId(), now);
        if (Math.abs(now) < WARNING) {
            return;
        }
        player.sendActionBar((now < 0 ? ChatColor.AQUA : ChatColor.GOLD) + "You are " + describe(now) + "!");
        if (Math.abs(now) >= LIMIT) {
            player.addPotionEffect(new PotionEffect(now < 0 ? PotionEffectType.SLOW : PotionEffectType.WEAKNESS, 60,
                    0));
            // It hurts, but it never kills
            if (getConfig().getBoolean("damage", true) && player.getHealth() > 2) {
                player.damage(1);
            }
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        heat.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        heat.remove(event.getPlayer().getUniqueId());
    }
}
