package com.leontab.blockinfo;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class BlockInfoPlugin extends JavaPlugin implements Listener {

    private static final int REACH = 8;

    private final Map<UUID, BossBar> bars = new HashMap<>();
    private Toggle toggle;

    @Override
    public void onEnable() {
        toggle = new Toggle(this, false);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::show), 5, 5);
    }

    @Override
    public void onDisable() {
        bars.values().forEach(BossBar::removeAll);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return toggle.run(sender, "The block info");
    }

    private void show(Player player) {
        BossBar bar = bars.get(player.getUniqueId());
        if (!toggle.isOn(player)) {
            if (bar != null) {
                bar.setVisible(false);
            }
            return;
        }
        RayTraceResult hit = player.getWorld().rayTrace(player.getEyeLocation(), player.getEyeLocation().getDirection(),
                REACH, FluidCollisionMode.SOURCE_ONLY, false, 0, entity -> !entity.equals(player));
        String text = hit == null ? null : hit.getHitEntity() != null ? describe(hit.getHitEntity())
                : describe(hit.getHitBlock().getBlockData());
        if (bar == null) {
            bar = Bukkit.createBossBar("", BarColor.WHITE, BarStyle.SOLID);
            bar.addPlayer(player);
            bars.put(player.getUniqueId(), bar);
        }
        bar.setVisible(text != null);
        if (text != null) {
            bar.setTitle(text);
        }
    }

    /** "OAK_LOG" becomes "Oak log". */
    static String nice(String name) {
        String text = name.toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    static String describe(BlockData data) {
        String text = nice(data.getMaterial().getKey().getKey());
        if (data instanceof Ageable plant && plant.getMaximumAge() > 0) {
            text += ChatColor.GREEN + " " + plant.getAge() * 100 / plant.getMaximumAge() + "% grown";
        }
        return text;
    }

    private static String describe(Entity entity) {
        String text = nice(entity.getType().getKey().getKey());
        return entity instanceof LivingEntity living
                ? text + ChatColor.RED + " " + Math.ceil(living.getHealth()) / 2 + " hearts" : text;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        BossBar bar = bars.remove(event.getPlayer().getUniqueId());
        if (bar != null) {
            bar.removeAll();
        }
    }
}
