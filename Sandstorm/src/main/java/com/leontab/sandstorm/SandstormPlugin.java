package com.leontab.sandstorm;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SandstormPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getScheduler().runTaskTimer(this, () -> getServer().getOnlinePlayers().forEach(this::check), 40,
                40);
    }

    private static boolean isDesert(Biome biome) {
        return biome == Biome.DESERT || biome.name().contains("BADLANDS");
    }

    void check(Player player) {
        World world = player.getWorld();
        Block head = player.getEyeLocation().getBlock();
        if (!world.hasStorm() || !isDesert(head.getBiome())
                || player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR
                || world.getHighestBlockYAt(head.getX(), head.getZ()) > head.getY()) {
            return;
        }
        player.playSound(player.getLocation(), Sound.WEATHER_RAIN_ABOVE, 1, 0.5f);
        if (player.getInventory().getHelmet() == null) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 60, 0));
            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0));
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                    new TextComponent(ChatColor.YELLOW + "A sandstorm! Put a helmet on or find a roof."));
        }
    }
}
