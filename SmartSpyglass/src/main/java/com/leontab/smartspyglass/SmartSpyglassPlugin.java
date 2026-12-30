package com.leontab.smartspyglass;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;

import java.util.Locale;

public class SmartSpyglassPlugin extends JavaPlugin {

    private Toggle toggle;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        toggle = new Toggle(this, true);
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player player : getServer().getOnlinePlayers()) {
                if (player.isHandRaised() && player.getInventory().getItem(player.getHandRaised()).getType()
                        == Material.SPYGLASS && toggle.isOn(player)) {
                    look(player);
                }
            }
        }, 4, 4);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return toggle.run(sender, "The smart spyglass");
    }

    private void look(Player player) {
        int range = Math.max(5, Math.min(300, getConfig().getInt("range", 120)));
        Location eyes = player.getEyeLocation();
        RayTraceResult hit = player.getWorld().rayTrace(eyes, eyes.getDirection(), range, FluidCollisionMode.NEVER,
                true,
                0.3, entity -> !entity.equals(player) && !(entity instanceof Player other && !player.canSee(other)));
        if (hit == null) {
            return;
        }
        double distance = hit.getHitPosition().distance(eyes.toVector());
        String text = hit.getHitEntity() != null ? text(hit.getHitEntity(), distance)
                : text(hit.getHitBlock(), distance);
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(text));
    }

    static String text(Entity entity, double distance) {
        String name = entity.getCustomName() != null ? entity.getCustomName() : entity instanceof Player player
                ? player.getName() : entity.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        String health = entity instanceof LivingEntity living
                ? ChatColor.RED + " ❤ " + Math.round(living.getHealth()) : "";
        return ChatColor.YELLOW + name + health + ChatColor.GRAY + " " + Math.round(distance) + " blocks";
    }

    static String text(Block block, double distance) {
        return ChatColor.YELLOW + block.getType().getKey().getKey().replace('_', ' ') + ChatColor.GRAY + " at "
                + block.getX() + ", " + block.getY() + ", " + block.getZ() + ", " + Math.round(distance) + " blocks";
    }
}
