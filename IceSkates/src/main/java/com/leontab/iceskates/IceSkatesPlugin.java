package com.leontab.iceskates;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;
import java.util.Set;

public class IceSkatesPlugin extends JavaPlugin {

    private static final Set<Material> ICE = Set.of(Material.ICE, Material.PACKED_ICE, Material.BLUE_ICE,
            Material.FROSTED_ICE);

    private SpecialItem skates;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        skates = new SpecialItem(this, "iceskates", Material.LEATHER_BOOTS, "Ice skates", "Find some ice!")
                .craftedFrom(1, "   ", " B ", "I I", Map.of('B', Material.LEATHER_BOOTS, 'I', Material.IRON_INGOT));
        getServer().getScheduler().runTaskTimer(this, () -> getServer().getOnlinePlayers().forEach(this::check), 5, 5);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return skates.give(sender, args);
    }

    private void check(Player player) {
        if (!skates.is(player.getInventory().getBoots())) {
            return;
        }
        Material ground = player.getLocation().subtract(0, 0.3, 0).getBlock().getType();
        if (ICE.contains(ground)) {
            int speed = Math.max(1, Math.min(20, getConfig().getInt("speed", 5)));
            player.removePotionEffect(PotionEffectType.SLOW);
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 15, speed - 1, true, false));
        } else if (ground.isSolid()) {
            player.removePotionEffect(PotionEffectType.SPEED);
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 15, 1, true, false));
        }
    }
}
